#!/usr/bin/env python3
"""Black-box checks for EP01-EP14 against the real running Jakarta EE application.

Requires only Python 3.10+. Adds uniquely named test orders; does not delete data.
Run against a freshly started demo for deterministic startup-scenario assertions.
"""
from __future__ import annotations

import argparse
import base64
import copy
import json
import secrets
import sys
import time
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime
from typing import Any


class Api:
    def __init__(self, base_url: str, password: str, timeout: float) -> None:
        self.base_url = base_url.rstrip('/')
        self.password = password
        self.timeout = timeout
        self.checks = 0

    def request(self, method: str, path: str, role: str | None = 'manager',
                body: Any = None, expected: int | tuple[int, ...] = 200,
                raw: bytes | None = None, content_type: str = 'application/json',
                password: str | None = None) -> tuple[Any, Any, int]:
        headers = {'Accept': 'application/json'}
        if role:
            credentials = f'{role}:{self.password if password is None else password}'.encode()
            headers['Authorization'] = 'Basic ' + base64.b64encode(credentials).decode()
        data = raw if raw is not None else (json.dumps(body).encode() if body is not None else None)
        if data is not None:
            headers['Content-Type'] = content_type
        request = urllib.request.Request(self.base_url + path, method=method, headers=headers, data=data)
        try:
            response = urllib.request.urlopen(request, timeout=self.timeout)
        except urllib.error.HTTPError as error:
            response = error
        with response:
            status = response.status
            response_headers = response.headers
            text = response.read().decode()
        try:
            payload = json.loads(text) if text else None
        except json.JSONDecodeError as error:
            raise AssertionError(f'{method} {path}: non-JSON response {status}: {text[:200]}') from error
        allowed = (expected,) if isinstance(expected, int) else expected
        assert status in allowed, f'{method} {path} [{role}]: expected {allowed}, got {status}: {payload}'
        if payload is not None:
            assert 'application/json' in response_headers.get('Content-Type', ''), response_headers
        if status >= 400:
            assert isinstance(payload, dict) and isinstance(payload.get('code'), str) and payload.get('message'), payload
            assert set(payload) == {'code', 'message'}, payload
        self.checks += 1
        return payload, response_headers, status


def product(code: str, name: str, kind: str = 'ELECTRONICS', quantity: int = 1) -> dict[str, Any]:
    return {'code': code, 'name': name, 'type': kind, 'quantity': quantity}


def sensor(identifier: str, kind: str, product_code: str | None = None) -> dict[str, Any]:
    return {'id': identifier, 'type': kind, 'productCode': product_code}


def volume(number: int, sensors: list[dict[str, Any]], products: list[dict[str, Any]] | None = None) -> dict[str, Any]:
    return {'number': number, 'warehouseId': number, 'packagingType': 'STANDARD_BOX',
            'products': products or [product('TV', 'Test television')], 'sensors': sensors}


def order(identifier: int, packages: list[dict[str, Any]], customer_id: int = 10001) -> dict[str, Any]:
    return {'id': identifier,
            'customer': {'id': customer_id, 'name': 'Maria Silva' if customer_id == 10001 else 'Joao Santos'},
            'packages': packages}


def run(api: Api, concurrency: bool) -> None:
    print('Authentication, roles and startup scenario')
    _, headers, _ = api.request('GET', '/orders', None, expected=401)
    assert 'Basic' in headers.get('WWW-Authenticate', '')
    api.request('GET', '/orders', 'manager', expected=401, password='incorrect')
    api.request('GET', '/orders', 'sensor', expected=403)
    api.request('POST', '/orders', 'manager', {}, expected=403)
    api.request('POST', '/orders', 'maria', {}, expected=403)
    api.request('POST', '/readings', 'logistics', {'sensorId': 'TEMP-001', 'value': -18}, expected=403)
    api.request('POST', '/readings', 'manager', {'sensorId': 'TEMP-001', 'value': -18}, expected=403)

    main, _, _ = api.request('GET', '/orders/23456')
    assert main['customer']['id'] == 10001 and main['packageNumbers'] == [1, 2, 3, 4]
    api.request('GET', '/orders/23457', 'maria', expected=404)
    api.request('GET', '/orders/23456', 'joao', expected=404)
    api.request('GET', '/orders/23457/packages', 'maria', expected=404)
    api.request('GET', '/orders/23457/packages/1', 'maria', expected=404)
    api.request('GET', '/sensors/TEMP-002', 'maria', expected=404)
    api.request('GET', '/sensors/TEMP-002/readings', 'maria', expected=404)
    for endpoint in ['/sensors', '/readings/latest', '/impacts']:
        api.request('GET', endpoint + '?orderId=23457', 'maria', expected=404)
    for state in ['IN_TRANSIT', 'DELIVERED']:
        own, _, _ = api.request('GET', '/orders?status=' + state, 'maria')
        assert all(item['customer']['id'] == 10001 for item in own)
    own_sensors, _, _ = api.request('GET', '/sensors', 'joao')
    assert own_sensors and all(item['orderId'] == 23457 for item in own_sensors)
    own_latest, _, _ = api.request('GET', '/readings/latest', 'joao')
    assert all(item['orderId'] == 23457 for item in own_latest)
    own_impacts, _, _ = api.request('GET', '/impacts', 'joao')
    assert all(item['customer']['id'] == 10002 for item in own_impacts)
    latest, _, _ = api.request('GET', '/readings/latest?type=TEMPERATURE')
    assert any(item['sensorId'] == 'TEMP-NEW' and item['reading'] is None for item in latest)
    assert not any(item['sensorId'] == 'TEMP-OLD' for item in latest)
    before, _, _ = api.request('GET', '/sensors/TEMP-OLD/readings')
    ignored, _, _ = api.request('POST', '/readings', 'sensor', {'sensorId': 'TEMP-OLD', 'value': 99}, expected=200)
    assert ignored == {'sensorId': 'TEMP-OLD', 'accepted': False, 'reason': 'INACTIVE_SENSOR'}
    after, _, _ = api.request('GET', '/sensors/TEMP-OLD/readings')
    assert before == after

    identifier = int(time.time() * 1000) * 100 + secrets.randbelow(100)
    prefix = f'TEST-{identifier}'
    ids = {name: prefix + '-' + name for name in ['TEMP', 'PRES', 'GPS', 'ACC', 'BOX', 'EMPTY', 'EXTRA', 'LATE']}
    payload = order(identifier, [volume(1, [sensor(ids['TEMP'], 'TEMPERATURE'),
        sensor(ids['PRES'], 'ATMOSPHERIC_PRESSURE'), sensor(ids['GPS'], 'GPS'),
        sensor(ids['ACC'], 'ACCELERATION', 'TV'), sensor(ids['BOX'], 'ACCELERATION'),
        sensor(ids['EMPTY'], 'TEMPERATURE')], [product('TV', 'Test television'), product('CABLE', 'Test cable', quantity=2)])])
    print(f'EP01-EP10: order {identifier}, volumes, associations and filters')
    created, headers, _ = api.request('POST', '/orders', 'logistics', payload, expected=201)
    assert created['id'] == identifier and created['status'] == 'IN_TRANSIT' and created['packageNumbers'] == [1]
    assert headers.get('Location', '').endswith(f'/api/orders/{identifier}')
    api.request('POST', '/orders', 'logistics', payload, expected=409)
    added, _, _ = api.request('POST', f'/orders/{identifier}/packages', 'logistics',
                            volume(2, [sensor(ids['EXTRA'], 'TEMPERATURE')]), expected=201)
    assert added['number'] == 2 and added['warehouseId'] == 2
    api.request('POST', f'/orders/{identifier}/packages', 'logistics',
                volume(2, [sensor(prefix + '-DUP', 'TEMPERATURE')]), expected=409)
    listed, _, _ = api.request('GET', '/orders')
    assert any(item['id'] == identifier for item in listed)
    detail, _, _ = api.request('GET', f'/orders/{identifier}')
    assert detail['packageNumbers'] == [1, 2]
    packages, _, _ = api.request('GET', f'/orders/{identifier}/packages')
    assert [item['number'] for item in packages] == [1, 2]
    detail, _, _ = api.request('GET', f'/orders/{identifier}/packages/1')
    assert len(detail['products']) == 2 and len(detail['sensors']) == 6
    assert all(item['active'] for item in detail['sensors'])
    filtered, _, _ = api.request('GET', f'/sensors?orderId={identifier}&packageNumber=1&type=TEMPERATURE')
    assert {item['id'] for item in filtered} == {ids['TEMP'], ids['EMPTY']}
    detail, _, _ = api.request('GET', '/sensors/' + ids['ACC'])
    assert detail['productCode'] == 'TV' and detail['orderId'] == identifier and detail['packageNumber'] == 1

    print('EP11-EP14: all reading types, history, latest values and product/volume impacts')
    readings = []
    for kind, value, expected_type, unit in [
        ('TEMP', -18.5, 'TEMPERATURE', 'C'), ('TEMP', -17.4, 'TEMPERATURE', 'C'),
        ('PRES', 1013.2, 'ATMOSPHERIC_PRESSURE', 'hPa'),
        ('GPS', {'latitude': 39.744, 'longitude': -8.807}, 'GPS', 'degrees'),
        ('ACC', 5.0, 'ACCELERATION', 'g'), ('BOX', 3.6, 'ACCELERATION', 'g')]:
        reading, _, _ = api.request('POST', '/readings', 'sensor', {'sensorId': ids[kind], 'value': value}, expected=201)
        assert reading['type'] == expected_type and reading['unit'] == unit and reading['value'] == value
        assert reading['orderId'] == identifier and reading['packageNumber'] == 1 and reading['id'] > 0
        assert reading['timestamp'].endswith('Z') and 'productCode' in reading
        datetime.fromisoformat(reading['timestamp'].replace('Z', '+00:00'))
        readings.append(reading)
    history, _, _ = api.request('GET', '/sensors/' + ids['TEMP'] + '/readings')
    assert [item['value'] for item in history] == [-18.5, -17.4]
    assert [(item['timestamp'], item['id']) for item in history] == sorted((item['timestamp'], item['id']) for item in history)
    timestamp = readings[0]['timestamp']
    equal_range, _, _ = api.request('GET', f"/sensors/{ids['TEMP']}/readings?from={timestamp}&to={timestamp}")
    assert readings[0]['id'] in [item['id'] for item in equal_range]
    latest, _, _ = api.request('GET', f'/readings/latest?orderId={identifier}&packageNumber=1')
    assert len(latest) == 6 and [item['sensorId'] for item in latest] == sorted(item['sensorId'] for item in latest)
    assert next(item for item in latest if item['sensorId'] == ids['EMPTY'])['reading'] is None
    assert next(item for item in latest if item['sensorId'] == ids['TEMP'])['reading']['value'] == -17.4
    impacts, _, _ = api.request('GET', f'/impacts?orderId={identifier}')
    assert len(impacts) == 2
    assert [item['code'] for item in next(item for item in impacts if item['sensorId'] == ids['ACC'])['products']] == ['TV']
    assert {item['code'] for item in next(item for item in impacts if item['sensorId'] == ids['BOX'])['products']} == {'TV', 'CABLE'}
    assert [(item['timestamp'], item['readingId']) for item in impacts] == sorted(((item['timestamp'], item['readingId']) for item in impacts), reverse=True)

    print('Validation, unknown resources and atomic registration failures')
    for path in ['/orders/0', '/orders/not-a-number', '/orders?status=ALL', '/sensors?active=yes',
                 '/sensors?type=HUMIDITY', '/sensors?packageNumber=1', '/readings/latest?packageNumber=1',
                 '/impacts?packageNumber=1', '/impacts?from=2026-11-02T00:00:00Z&to=2026-11-01T00:00:00Z']:
        api.request('GET', path, expected=400)
    api.request('GET', '/orders/9223372036854775807', expected=404)
    api.request('GET', f'/orders/{identifier}/packages/999', expected=404)
    api.request('POST', '/readings', 'sensor', {'sensorId': prefix + '-UNKNOWN', 'value': 1}, expected=404)
    for body in [
        {'sensorId': ids['TEMP'], 'value': 1, 'timestamp': '2026-11-01T00:00:00Z'},
        {'sensorId': ids['TEMP'], 'value': {'latitude': 1, 'longitude': 2}},
        {'sensorId': ids['GPS'], 'value': 5}, {'sensorId': ids['PRES'], 'value': -1},
        {'sensorId': ids['ACC'], 'value': -1},
        {'sensorId': ids['GPS'], 'value': {'latitude': 91, 'longitude': 0}},
        {'sensorId': ids['GPS'], 'value': {'latitude': 0, 'longitude': 0, 'altitude': 2}},
        {'sensorId': ids['TEMP'], 'value': '18'}, {'sensorId': ids['TEMP']},
        {'sensorId': ids['TEMP'], 'value': None}]:
        api.request('POST', '/readings', 'sensor', body, expected=400)
    api.request('POST', '/readings', 'sensor', raw=b'{bad json', expected=400)
    api.request('POST', '/readings', 'sensor', raw=b'null', expected=400)
    api.request('POST', '/readings', 'sensor', raw=b'{}', content_type='text/plain', expected=415)
    api.request('POST', f'/orders/{identifier}/packages', 'logistics', raw=b'', expected=400)
    api.request('PUT', f'/orders/{identifier}/status', 'logistics', {'status': 'IN_TRANSIT'}, expected=400)
    duplicate = order(identifier + 1, [volume(1, [sensor(ids['TEMP'], 'TEMPERATURE')])])
    api.request('POST', '/orders', 'logistics', duplicate, expected=409)
    api.request('GET', f'/orders/{identifier + 1}', expected=404)
    invalid = copy.deepcopy(payload); invalid['id'] = identifier + 2
    for index, item in enumerate(invalid['packages'][0]['sensors']): item['id'] = prefix + '-INVALID-' + str(index)
    invalid['packages'][0]['sensors'][0]['productCode'] = 'NOT-IN-VOLUME'
    api.request('POST', '/orders', 'logistics', invalid, expected=400)
    api.request('GET', f'/orders/{identifier + 2}', expected=404)
    invalid['packages'][0]['sensors'][0]['productCode'] = None
    invalid['packages'][0]['products'].append(copy.deepcopy(invalid['packages'][0]['products'][0]))
    api.request('POST', '/orders', 'logistics', invalid, expected=400)
    api.request('GET', f'/orders/{identifier + 2}', expected=404)
    invalid = copy.deepcopy(payload); invalid['id'] = identifier + 2
    invalid['unexpected'] = True
    api.request('POST', '/orders', 'logistics', invalid, expected=400)

    print('EP07/EP08: partial delivery, later volumes, complete delivery and ignored messages')
    api.request('PUT', f'/orders/{identifier}/packages/2/status', 'logistics', {'status': 'DELIVERED'})
    api.request('PUT', f'/orders/{identifier}/packages/2/status', 'logistics', {'status': 'DELIVERED'})
    still_active, _, _ = api.request('GET', '/sensors/' + ids['TEMP'])
    assert still_active['active']
    api.request('POST', '/readings', 'sensor', {'sensorId': ids['EXTRA'], 'value': 20}, expected=200)
    extra_history, _, _ = api.request('GET', '/sensors/' + ids['EXTRA'] + '/readings')
    assert extra_history == []
    api.request('PUT', f'/orders/{identifier}/packages/1/status', 'logistics', {'status': 'DELIVERED'})
    still_open, _, _ = api.request('GET', f'/orders/{identifier}')
    assert still_open['status'] == 'IN_TRANSIT'
    api.request('POST', f'/orders/{identifier}/packages', 'logistics',
                volume(3, [sensor(ids['LATE'], 'TEMPERATURE')]), expected=201)
    delivered, _, _ = api.request('PUT', f'/orders/{identifier}/status', 'logistics', {'status': 'DELIVERED'})
    assert delivered['status'] == 'DELIVERED'
    api.request('PUT', f'/orders/{identifier}/status', 'logistics', {'status': 'DELIVERED'})
    for name in ['TEMP', 'ACC', 'LATE']:
        result, _, _ = api.request('POST', '/readings', 'sensor', {'sensorId': ids[name], 'value': 100}, expected=200)
        assert result['accepted'] is False
    # An inactive known sensor ignores any structurally valid reading shape, even one for another type.
    result, _, _ = api.request('POST', '/readings', 'sensor', {'sensorId': ids['TEMP'], 'value': {'latitude': 0, 'longitude': 0}}, expected=200)
    assert result['accepted'] is False
    current, _, _ = api.request('GET', f'/readings/latest?orderId={identifier}')
    assert current == []
    current, _, _ = api.request('GET', f'/sensors?orderId={identifier}')
    assert current == []
    inactive, _, _ = api.request('GET', f'/sensors?orderId={identifier}&active=false')
    assert len(inactive) == 8
    preserved, _, _ = api.request('GET', '/sensors/' + ids['TEMP'] + '/readings')
    assert preserved == history
    preserved_impacts, _, _ = api.request('GET', f'/impacts?orderId={identifier}')
    assert preserved_impacts == impacts
    api.request('POST', f'/orders/{identifier}/packages', 'logistics',
                volume(4, [sensor(prefix + '-AFTER', 'TEMPERATURE')]), expected=409)

    if concurrency:
        print('Concurrent creation; telemetry serialized with delivery')
        concurrent_id = identifier + 3
        concurrent_sensor = prefix + '-RACE'
        request = order(concurrent_id, [volume(1, [sensor(concurrent_sensor, 'ACCELERATION')])])
        with ThreadPoolExecutor(max_workers=2) as pool:
            futures = [pool.submit(api.request, 'POST', '/orders', 'logistics', request, (201, 409)) for _ in range(2)]
            statuses = sorted(future.result()[2] for future in futures)
        assert statuses == [201, 409], statuses
        with ThreadPoolExecutor(max_workers=8) as pool:
            futures = [pool.submit(api.request, 'POST', '/readings', 'sensor',
                                   {'sensorId': concurrent_sensor, 'value': 5}, (200, 201)) for _ in range(12)]
            delivery = pool.submit(api.request, 'PUT', f'/orders/{concurrent_id}/status', 'logistics', {'status': 'DELIVERED'})
            delivery.result()
            results = [future.result() for future in futures]
        accepted_count = sum(status == 201 for _, _, status in results)
        race_history, _, _ = api.request('GET', f'/sensors/{concurrent_sensor}/readings')
        assert len(race_history) == accepted_count
        for _ in range(4):
            api.request('POST', '/readings', 'sensor', {'sensorId': concurrent_sensor, 'value': 9}, expected=200)
        final_history, _, _ = api.request('GET', f'/sensors/{concurrent_sensor}/readings')
        assert final_history == race_history
    print(f'PASS: {api.checks} HTTP assertions plus payload/lifecycle checks. All 14 operations exercised.')
    print('Test orders remain available for inspection. Restart/redeploy the demo backend to reset the scenario.')


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--base-url', default='http://localhost:8080/academics/api')
    parser.add_argument('--password', default='demo123', help='Shared password of the seeded demo users')
    parser.add_argument('--timeout', type=float, default=20)
    parser.add_argument('--skip-concurrency', action='store_true')
    args = parser.parse_args()
    try:
        run(Api(args.base_url, args.password, args.timeout), not args.skip_concurrency)
    except (AssertionError, urllib.error.URLError, TimeoutError, OSError) as error:
        print(f'FAIL: {error}', file=sys.stderr)
        print('Start the backend with docker compose up --build and confirm its healthy status first.', file=sys.stderr)
        return 1
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
