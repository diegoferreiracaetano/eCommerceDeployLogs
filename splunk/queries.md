# Splunk Queries and Alert

Use index `ecommerce` and source type `springboot:ecommerce`.

## Metrics indexed by the application

The application logs metrics in key/value format through logger `ecommerce.metrics`:

- `metric=CreateUser outcome=success`
- `metric=CreateUser outcome=failure`
- `metric=Exception outcome=failure`
- `metric=OrderRequest outcome=success`
- `metric=OrderRequest outcome=failure`

## Query: CreateUser success rate per minute

```spl
index=ecommerce metric=CreateUser
| timechart span=1m count(eval(outcome="success")) as successes count as total
| eval success_rate=round((successes/total)*100, 2)
```

## Query: Order request success rate per minute

```spl
index=ecommerce metric=OrderRequest
| timechart span=1m count(eval(outcome="success")) as successes count as total
| eval success_rate=round((successes/total)*100, 2)
```

## Query: Exceptions

```spl
index=ecommerce metric=Exception
| stats count by exception message
```

## Alert setup

Create alert name: `CreateUser failure spike`

Search:

```spl
index=ecommerce metric=CreateUser outcome=failure
| stats count as failures
| where failures > 5
```

Schedule: every 5 minutes.

Trigger condition: number of results is greater than 0.

Action: email or webhook to the on-call destination configured in Splunk.
