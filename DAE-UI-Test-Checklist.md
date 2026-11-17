# Smart Packaging Monitor · Manual UI checklist

Use one disposable customer and follow their order from registration to delivery. Tick a step only after the displayed result matches. EP numbers refer to the root API specification.

## Before you start

- [ ] Open the running app at `http://localhost:3000`. Open browser DevTools → **Network → Fetch/XHR** and enable **Preserve log**. Every request below is triggered by the UI. Click a request to see its method, path, status and JSON. Successful reads and updates return **200** unless indicated otherwise.
- [ ] Have the local demo accounts ready: `admin`, `manager` and `joao`, all with password `demo123`. The default service tokens are `local-logistics-demo` and `local-sensor-demo`; substitute your configured values if different.
- [ ] Use an unused run number **R**, e.g. `81001`. Use it as the order ID and replace `R` in the examples below. Use two unused product IDs, e.g. `810011` and `810012`. Keep the customer ID and both generated package IDs handy.

## 1. Create the customer as admin

- [ ] **EP01 · POST auth/login** — On **Sign in**, try `admin` with a wrong password. Expect **401**. Sign in with the correct password. Expect **200**, a token in the login response and **Administrator · ADMIN** in the header.
- [ ] **EP02 · GET auth/me** — Click **Account** and reload the page. Check that the session survives and the profile response contains the same username, email, role and `active: true`.
- [ ] **EP38 · GET users** — Click **Users → Operation → Edit profile**. Open the **User** selector. Check the seeded accounts and their roles.
- [ ] **EP39 · POST users** — Choose **Create user**. Enter username `qa-R`, password `TestPass-1`, name `UI Tester`, email `qa-R@example.com`, role **CUSTOMER**. Click **Save**. Expect **201** and an active account. **Record its numeric ID from the response.**
- [ ] **EP42 · PUT users/{id}** — Choose **Edit profile**, select `qa-R`, change the email to `updated-R@example.com` and save. Check the returned ID, new email and unchanged role.
- [ ] **EP04 · POST auth/logout** — Click **Sign out**. Expect **200** and the login page. Enter `/orders` in the address bar while signed out; the app should return you to login.

## 2. Register and dispatch an order as manager

Sign in as `manager`. Use these values in the next two forms. The **package number** is entered by you; the **package ID** used later for delivery is assigned by the backend.

| Package number | Packaging | Product ID / name / quantity | Sensor identifiers and types |
|---|---|---|---|
| 1 | ISOTHERMAL | 810011 / Ice cream / 2 | TEMP-R · TEMPERATURE and GPS-R · GPS |
| 2 | ORIGINAL | 810012 / Television / 1 | ACC-R · ACCELERATION and PRES-R · PRESSURE |

- [ ] **EP33 · POST integration/logistics/orders** — Click **Logistics → Register order**. Enter the logistics token, order ID **R**, the recorded customer ID and name `UI Tester`. Enter package 1 only, using **Add sensor** for GPS. Try a wrong token first (**401**), then submit with the correct token (**201**). Check `READY_FOR_SHIPMENT` and `packageCount: 1`.
- [ ] **EP05 · GET orders** — Click **Orders**. Find **R** alongside orders belonging to other customers. Check the customer, one package and two active sensors.
- [ ] **EP34 · POST integration/logistics/orders/{id}/packages** — Click **View** on **R** → **Add packages or update delivery**. Enter the logistics token again. Choose **Add packages** and enter package **2** from the table, changing the default number from 1 to 2. Submit. Expect **201**, two sensors and `READY_FOR_SHIPMENT` for the added package.
- [ ] **EP35 · PATCH integration/logistics/orders/{id}/status** — On the same form choose **Dispatch order** and submit. Check the returned order ID and `IN_TRANSIT`.

## 3. Inspect the order, products and packages

Open **Orders → R → View**. Several panels load together. Each has its own **Refresh** button to repeat just that request.

- [ ] **EP06 · GET orders/{id}** and **EP08 · GET orders/{id}/status** — **Order** shows the customer and both packages. **Status** shows `IN_TRANSIT`, a shipment date and a package count of 2.
- [ ] **EP09 · GET orders/{id}/history** — **History** shows `READY_FOR_SHIPMENT` followed by `IN_TRANSIT`, with dates.
- [ ] **EP10 · GET orders/{id}/packages** — **Packages** shows numbers 1 and 2, each with one product and two sensors. **Record both package IDs** from the `id` column.
- [ ] **EP14 · GET orders/{id}/products** and **EP15 · GET products/{id}** — In **Products**, find Ice cream and Television. Click **View** on Television. Verify quantity 1, order **R** and the ID and number of package 2. Go back.
- [ ] **EP11 · GET packages/{id}**, **EP12 · GET packages/{id}/status**, **EP13 · GET packages/{id}/history** — In **Packages**, click **View** on package 1. Check its product and sensors, shipment date, empty delivery date, and the `CREATED` and `DISPATCHED` history entries.
- [ ] **EP18 · GET packages/{id}/sensors** and **EP17 · GET sensors/{id}** — In the **Sensors** panel, click **View** on TEMP-R. Verify its identifier, type, active status, numeric ID and owning package. Before any reading, expect **No reading recorded**; the latest-reading request can return **404** here.

## 4. Send readings and trace an impact

- [ ] **EP16 · GET sensors** and **EP19 · GET sensors/active** — Click the top navigation **Sensors**. Find all four new identifiers in both **All sensors** and **Active sensors**.
- [ ] **EP21 · POST sensors/{id}/readings** — Open **Sensor simulator**, enter the sensor token and select each device in turn. Send TEMP-R **5.4**, GPS-R **39.6 / -8.4** (latitude / longitude), and PRES-R **1013** using **Send once**. Each response should be **201** with the matching sensor ID, value and a backend timestamp.
- [ ] **Periodic simulation** — Select TEMP-R, set **Interval** to 2 seconds and click **Start periodic sending**. After two responses, click **Stop**. Wait another interval and check that new requests stop. **Clear log** should empty the simulator’s response list; stored history remains available.
- [ ] **EP21 · Impact threshold** — Select ACC-R, enter **2.5** and click **Trigger impact**. Expect a threshold message and no POST. Repeat with **5.0**. Expect **201**. Click **View history**.
- [ ] **EP20 · GET sensors/{id}/latest-reading**, **EP22 · GET sensors/{id}/readings**, **EP26 · GET sensors/{id}/readings/acceleration** — On ACC-R, check **Latest reading**, **Reading history** and **Acceleration readings**. All should show the accepted **5 G** reading. The suppressed value should be absent.
- [ ] **EP23 · GET readings/temperature/latest** — Click **Temperatures**. Find one latest TEMP-R row with order **R**, package 1’s ID and **5.4 CELSIUS**, even after periodic sends.
- [ ] **EP25 · GET packages/{id}/readings** and **EP27 · GET packages/{id}/location** — Open **Orders → R → Packages → View** for package 1. **Readings** shows temperature and GPS messages. **Last GPS position** shows **39.6, -8.4** and a timestamp. Package 2 should show **No GPS fix recorded**.
- [ ] **EP28 · GET alerts** and **EP29 · GET alerts/{id}** — Click **Alerts**. Find the **IMPACT** row for **R** and click **View**. Check **5 G**, the ACC-R sensor ID, package 2, order **R** and product Television.
- [ ] **EP30 · GET orders/{id}/alerts** and **EP32 · GET packages/{id}/events** — Open order **R** and find the same alert in **Alerts**. Open package 2 and find it in **Events**. Package 1’s **Events** should be empty.

## 5. Check customer access and password changes

- [ ] **EP07 · GET orders/mine** — Sign out, then sign in as `qa-R`. **Orders** should show only **R**, with two packages and one alert. Click **View** to record an order-view activity. The customer can follow package, product, sensor and alert detail links.
- [ ] **EP24 · GET readings/temperature/mine/latest** and **EP31 · GET alerts/mine** — Click **Temperatures**, then **Alerts**. Check that the temperature and impact belong to **R** and that other customers’ data is absent.
- [ ] **Ownership check** — While still signed in as `qa-R`, enter `http://localhost:3000/orders/23457` (Joao’s seeded order). Expect **404** on its data requests and no order details. Return to **Orders**. **Users**, **Logistics** and **Sensor simulator** should be absent from customer navigation.
- [ ] **EP03 · PUT auth/password** — Open **Account**. Verify the edited email. Enter `TestPass-1` as the current password and `TestPass-2` as the new one. Click **Change password and sign out**. Expect **200** and a return to login. Verify the old password fails and the new one works. Sign out.

## 6. Deliver the packages and confirm monitoring stops

- [ ] **EP36 · PATCH integration/logistics/packages/{id}/delivery** — Sign in as `manager`. Open **Logistics → Deliver package**. Enter the logistics token, **package 1’s generated ID** and the current UTC date/time. Submit. Check `DELIVERED`, the entered delivery date and both sensors `INACTIVE`. Reopen order **R**: it should still be **IN_TRANSIT**, with package 2 active.
- [ ] **EP21 · Inactive sensor** — Open TEMP-R’s **Reading history** and note the row count. In **Sensor simulator**, select TEMP-R, enter the sensor token and send **99**. Expect **204** and an empty response. Return to **View history**: the count and latest value should be unchanged.
- [ ] **EP37 · PATCH integration/logistics/orders/{id}/delivery** — Open **Logistics → Deliver whole order**, enter the token and **R**, then submit. Check `DELIVERED` and `deactivatedSensorCount: 2` for the two remaining sensors. Submit again and expect **0**. Reopen **Orders**, **Sensors**, **Temperatures** and **Alerts**: active count is zero, the four identifiers are absent from **Active sensors**, TEMP-R is absent from the manager’s latest temperatures, and the historical impact remains.
- [ ] **Last-package rule** — Register a second disposable order with one package, one new product ID and one new sensor identifier. Dispatch it, then use **Deliver package** on its only package. Verify that the order automatically becomes **DELIVERED** without using **Deliver whole order**.

## 7. Verify administrative changes and audit history

- [ ] **EP40 · PUT users/{id}/role** — Sign in as `admin`. Open **Users → Change role**, select `qa-R`, choose **MANAGER** and save. In a private browser window, sign in as `qa-R` with `TestPass-2`. Verify that **Orders** now lists multiple customers and the **Sensors** navigation is visible.
- [ ] **EP41 · PATCH users/{id}/status** — In the admin window choose **Change status**, select `qa-R`, clear **Active** and save. In the private window reload **Orders**: expect the session to be rejected. A fresh login should also fail. Re-enable **Active** as admin and confirm login works again.
- [ ] **EP43 · GET users/{id}/history** — In the admin window choose **View activity** and select `qa-R`. Check dated entries for login, order viewing, password change, logout, role change and status changes. Confirm that the entries belong to the disposable account.

**Finish:** Record any failed step with its EP number, role, resource ID, expected result and actual HTTP status or screen message. Leave passwords and bearer tokens out of screenshots.
