# Report

I did the unit and API levels, as we were allowed to choose two.

## 1. First defect
The test `subtotalOfExactly100HasNoDiscount` found it: it expected 100 but got 90.
The code used `>=`, and I changed it to `>`.
The second defect: a quantity of zero was accepted. I changed `< 0` to `<= 0`.

## 2. Fastest and slowest level
In the pipeline, the API job took 24s and the unit job took 27s (59s in total).
They are close because most of the time is setup.

## 3. Why this order
Unit tests need no server, so they find logic errors early.
If reversed, we would start the server and run API tests before finding a simple bug.

## 4. Changes for the pipeline
The tests did not change. The workflow starts the backend and waits until it responds.

## 5. Flaky or unexpected failure
I had no flaky test. The failures came from the two defects and the deliberate break.