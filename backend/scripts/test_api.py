#!/usr/bin/env python3
"""Exercise the 43 operations against a running local deployment. Creates test data."""
import argparse
from datetime import datetime, timezone
import json
import os
import secrets
from urllib.error import HTTPError
from urllib.request import Request, urlopen


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--base-url', default='http://localhost:8080/academics/api')
    parser.add_argument('--password', default='demo123', help='Password for the seeded admin, manager and joao accounts')
    args = parser.parse_args()
    logistics = os.getenv('LOGISTICS_TOKEN', 'local-logistics-demo')
    sensor_token = os.getenv('SENSOR_TOKEN', 'local-sensor-demo')
    checked = set()

    def call(ep, method, path, token=None, body=None, expected=200):
        headers = {'Accept': 'application/json'}
        if token:
            headers['Authorization'] = 'Bearer ' + token
        data = None
        if body is not None:
            data = json.dumps(body).encode()
            headers['Content-Type'] = 'application/json'
        request = Request(args.base_url.rstrip('/') + '/' + path, data, headers, method=method)
        try:
            response = urlopen(request, timeout=20)
        except HTTPError as error:
            response = error
        with response:
            raw = response.read()
            assert response.status == expected, (ep, method, path, expected, response.status, raw[:400])
            if expected == 204:
                assert raw == b''
            result = json.loads(raw) if raw else None
        if expected < 300:
            checked.add(ep)
        return result

    def login(username, password):
        result = call(1, 'POST', 'auth/login', body={'username': username, 'password': password})
        assert set(result) == {'token', 'username', 'name', 'email', 'role'}
        return result['token']

    admin = login('admin', args.password)
    manager = login('manager', args.password)
    other = login('joao', args.password)
    key = secrets.randbelow(10**10) + 10**10
    name = f'check-{key}'
    user = call(39, 'POST', 'users', admin, {'username': name, 'name': 'Test Customer', 'email': name + '@example.com',
                                               'password': 'first-password', 'role': 'CUSTOMER'}, 201)
    uid = user['id']
    customer = login(name, 'first-password')
    assert call(2, 'GET', 'auth/me', customer) == user
    assert any(u['id'] == uid for u in call(38, 'GET', 'users', admin))
    call(38, 'GET', 'users', manager, expected=403)
    call(5, 'GET', 'orders', customer, expected=403)
    call(5, 'GET', 'orders', expected=401)

    def parcel(number, types):
        return {'number': number, 'packagingType': 'ORIGINAL',
                'products': [{'id': key * 10 + number, 'name': f'Item {number}', 'quantity': 2}],
                'sensors': [{'identifier': f'TEST-{key}-{t}', 'type': t} for t in types]}

    integration = f'integration/logistics/orders/{key}'
    path = f'orders/{key}'
    registration = {'id': key, 'customer': {'id': uid, 'name': 'Test Customer'},
                    'packages': [parcel(1, ['TEMPERATURE', 'GPS'])]}
    call(33, 'POST', 'integration/logistics/orders', manager, registration, 403)
    created = call(33, 'POST', 'integration/logistics/orders', logistics, registration, 201)
    assert created['status'] == 'READY_FOR_SHIPMENT' and created['packageCount'] == 1
    added = call(34, 'POST', integration + '/packages', logistics, {'packages': [parcel(2, ['ACCELERATION', 'PRESSURE'])]}, 201)
    assert added['packages'][0]['status'] == 'READY_FOR_SHIPMENT'
    assert any(o['id'] == key and o['activeSensorCount'] == 4 for o in call(5, 'GET', 'orders', manager))
    assert any(o['id'] == key for o in call(7, 'GET', 'orders/mine', customer))
    details = call(6, 'GET', path, customer)
    assert details['customer']['id'] == uid and details['packageCount'] == len(details['packages']) == 2
    call(6, 'GET', path, other, expected=404)
    packages = call(10, 'GET', path + '/packages', customer)
    first, second = (f"packages/{p['id']}" for p in packages)
    product = call(14, 'GET', path + '/products', customer)[0]
    assert call(15, 'GET', f"products/{product['id']}", customer)['package']['id'] == product['packageId']
    sensors = {}
    for group in (first, second):
        detail = call(11, 'GET', group, customer)
        assert detail['sensors'] == call(18, 'GET', group + '/sensors', customer)
        for sensor in detail['sensors']:
            sensors[sensor['type']] = sensor
    assert len(sensors) == 4
    all_ids = {s['id'] for s in call(16, 'GET', 'sensors', manager)}
    active_ids = {s['id'] for s in call(19, 'GET', 'sensors/active', manager)}
    assert {s['id'] for s in sensors.values()} <= active_ids <= all_ids

    gps = {'latitude': 39.6, 'longitude': -8.4}
    for kind, value in [('GPS', gps), ('TEMPERATURE', 5.4), ('PRESSURE', 1013), ('ACCELERATION', 5.0)]:
        sensor = sensors[kind]
        endpoint = f"sensors/{sensor['id']}"
        reading = {'identifier': sensor['identifier'], 'value': value}
        call(21, 'POST', endpoint + '/readings', logistics, reading, 403)
        received = call(21, 'POST', endpoint + '/readings', sensor_token, reading, 201)
        assert received['sensorId'] == sensor['id'] and received['value'] == value
        assert call(17, 'GET', endpoint, customer)['latestReading']['value'] == value
        assert call(20, 'GET', endpoint + '/latest-reading', customer)['timestamp'] == received['timestamp']
        assert call(22, 'GET', endpoint + '/readings', customer)[0]['id'] == received['id']
        call(22, 'GET', endpoint + '/readings', other, expected=404)
    assert call(27, 'GET', first + '/location', customer)['longitude'] == gps['longitude']
    assert len(call(25, 'GET', first + '/readings', customer)) == 2
    assert any(r['orderId'] == key for r in call(23, 'GET', 'readings/temperature/latest', manager))
    assert [r['orderId'] for r in call(24, 'GET', 'readings/temperature/mine/latest', customer)] == [key]
    impacts = call(26, 'GET', f"sensors/{sensors['ACCELERATION']['id']}/readings/acceleration", customer)
    aid = impacts[0]['id']
    assert any(a['id'] == aid for a in call(28, 'GET', 'alerts', manager))
    assert call(29, 'GET', f'alerts/{aid}', customer)['product']['id'] == key * 10 + 2
    call(29, 'GET', f'alerts/{aid}', other, expected=404)
    assert call(30, 'GET', path + '/alerts', customer)[0]['id'] == aid
    assert call(31, 'GET', 'alerts/mine', customer)[0]['id'] == aid
    assert call(32, 'GET', second + '/events', customer)[0]['id'] == aid

    call(35, 'PATCH', integration + '/status', logistics, {'status': 'IN_TRANSIT'})
    assert call(8, 'GET', path + '/status', customer)['status'] == 'IN_TRANSIT'
    assert call(12, 'GET', first + '/status', customer)['shipmentDate']
    when = datetime.now(timezone.utc).replace(tzinfo=None).isoformat()
    delivery = call(36, 'PATCH', 'integration/logistics/' + first + '/delivery', logistics, {'deliveryDate': when})
    assert datetime.fromisoformat(delivery['deliveryDate']) == datetime.fromisoformat(when) and all(s['status'] == 'INACTIVE' for s in delivery['sensors'])
    assert call(8, 'GET', path + '/status', customer)['status'] == 'IN_TRANSIT'
    sensor = sensors['TEMPERATURE']
    reading_path = f"sensors/{sensor['id']}/readings"
    call(21, 'POST', reading_path, sensor_token, {'identifier': sensor['identifier'], 'value': 8.8}, 204)
    assert len(call(22, 'GET', reading_path, customer)) == 1
    assert [e['action'] for e in call(13, 'GET', first + '/history', customer)] == ['CREATED', 'DISPATCHED', 'DELIVERED']
    assert call(37, 'PATCH', integration + '/delivery', logistics)['deactivatedSensorCount'] == 2
    assert call(37, 'PATCH', integration + '/delivery', logistics)['deactivatedSensorCount'] == 0
    assert [e['action'] for e in call(9, 'GET', path + '/history', customer)] == ['READY_FOR_SHIPMENT', 'IN_TRANSIT', 'DELIVERED']

    # EP36 alone must also close the order when its last package is delivered.
    extra = key + 10**12
    p = parcel(1, ['PRESSURE'])
    p['products'][0]['id'] = extra
    p['sensors'][0]['identifier'] += '-extra'
    call(33, 'POST', 'integration/logistics/orders', logistics, {**registration, 'id': extra, 'packages': [p]}, 201)
    call(35, 'PATCH', f'integration/logistics/orders/{extra}/status', logistics, {'status': 'IN_TRANSIT'})
    pid = call(10, 'GET', f'orders/{extra}/packages', customer)[0]['id']
    call(36, 'PATCH', f'integration/logistics/packages/{pid}/delivery', logistics, {'deliveryDate': when})
    assert call(8, 'GET', f'orders/{extra}/status', customer)['status'] == 'DELIVERED'

    account = f'users/{uid}'
    call(42, 'PUT', account, admin, {'name': 'Updated Customer', 'email': 'updated@example.com'})
    call(3, 'PUT', 'auth/password', customer, {'currentPassword': 'first-password', 'newPassword': 'next-password'})
    call(2, 'GET', 'auth/me', customer, expected=401)
    customer = login(name, 'next-password')
    assert call(2, 'GET', 'auth/me', customer)['name'] == 'Updated Customer'
    call(4, 'POST', 'auth/logout', customer)
    call(2, 'GET', 'auth/me', customer, expected=401)
    call(40, 'PUT', account + '/role', admin, {'role': 'MANAGER'})
    updated = login(name, 'next-password')
    assert call(2, 'GET', 'auth/me', updated)['role'] == 'MANAGER'
    call(41, 'PATCH', account + '/status', admin, {'active': False})
    call(2, 'GET', 'auth/me', updated, expected=401)
    call(1, 'POST', 'auth/login', body={'username': name, 'password': 'next-password'}, expected=401)
    actions = {a['action'] for a in call(43, 'GET', account + '/history', admin)}
    assert {'LOGIN', 'ORDER_VIEWED', 'LOGOUT', 'ROLE_CHANGED', 'STATUS_CHANGED'} <= actions
    assert checked == set(range(1, 44)), sorted(set(range(1, 44)) - checked)
    print(f'All 43 operations passed. Test order {key}, user {name}.')


if __name__ == '__main__':
    main()
