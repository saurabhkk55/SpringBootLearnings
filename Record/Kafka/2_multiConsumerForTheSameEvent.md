In kafka let say consume pick a event from partition and consumer takes 5 minutes to complete its work, in the meantime can any other consumer consume the same event from the same partition or the event will be deleted as sson as event is picked by the first consumer?

---

No, **Kafka does not delete an event as soon as a consumer picks it up.** The event remains in the partition, and another consumer cannot normally consume that same event while the first consumer is processing it, provided both consumers belong to the same consumer group.

Let's understand this with an example.

## **1. Scenario: Two consumers in the same consumer group**

Suppose we have:

- Topic: `order-events`
- Partition: `Partition-0`
- Consumer Group: `order-service-group`
- Consumers: `Consumer-1` and `Consumer-2`

**Kafka Partition-0**

## **101**

Event

## **102**

Event

## **103**

Event

## **104**

Event

**Consumer-1**

Processing Event 101

Takes 5 minutes to complete processing.

**Consumer-2**

Cannot access Partition-0

Because Partition-0 is assigned to Consumer-1.

**Important Kafka rule:**

Within the same consumer group, one partition is assigned to only one consumer at a time.

Therefore:

- Consumer-1 receives Event 101.
- Consumer-1 starts processing it.
- Consumer-2 cannot consume Event 101 from that same partition.
- Consumer-2 also cannot consume Event 102 from that partition.
- Consumer-1 can continue polling and processing subsequent events depending on the application's processing strategy.

## **2. Does Kafka delete the event after consumption?**

No.

Kafka maintains events in the partition according to its retention configuration.

For example:

| Event   | Offset |
| ------- | ------ |
| Event A | 0      |
| Event B | 1      |
| Event C | 2      |
| Event D | 3      |

Suppose Consumer-1 reads Event A (offset 0).

Kafka does not remove Event A.

Instead, Kafka maintains a **committed offset** for the consumer group.

For example:

- Current event being processed: offset 0
- Last committed offset: 0 (meaning the next event to consume is offset 0, if offset 0 has not yet been committed past)

After successful processing, the consumer commits offset 1, meaning the next event to consume is offset 1.

The actual event remains in Kafka until retention or log compaction removes it.

## **3. What if Consumer-1 crashes during those 5 minutes?**

This is an important scenario.

Suppose:

1. Consumer-1 receives Event A (offset 0).
2. Consumer-1 starts processing.
3. Processing takes 5 minutes.
4. After 2 minutes, Consumer-1 crashes.
5. Offset 0 was not committed.

Kafka detects that Consumer-1 has failed and may reassign its partition to another consumer in the same group.

Consumer-2 can then receive Event A (offset 0) and process it again.

**Failure and reassignment**

1. **Consumer-1**

   Receives Event A (offset 0).
2. **Processing starts**

   Consumer-1 crashes before committing the offset.
3. **Partition reassignment**

   Kafka assigns the partition to Consumer-2.
4. **Consumer-2**

   Reads Event A again and processes it.

Possible duplicate processing

This is why we generally design Kafka consumers to be idempotent.

## **4. What if two consumers belong to different consumer groups?**

This is where things become interesting.

Suppose:

- Consumer-1 belongs to `order-service-group`.
- Consumer-2 belongs to `analytics-service-group`.

Both consumer groups can independently consume the same event from the same partition.

**Kafka Topic: order-events**

**Partition-0**

# **Event A**

Offset 0

**Consumer Group 1**

Consumer-1

Processes Event A

**Consumer Group 2**

Consumer-2

Processes Event A

Each consumer group maintains its own committed offsets.

For example:

- Order Service processes the event to update order status.
- Analytics Service processes the same event to update analytics.

Both independently receive Event A.

## **5. What happens if processing takes 5 minutes? (Important interview concept)**

Kafka has a configuration called:

`max.poll.interval.ms`

It defines the maximum time between calls to `poll()` before Kafka considers the consumer to have failed or stopped making progress.

The default is 5 minutes (300,000 milliseconds).

If your processing takes longer than this without calling `poll()`, the consumer can lose its partition assignment and trigger a rebalance.

Other important configurations:

| Configuration          | Purpose                                             |
| ---------------------- | --------------------------------------------------- |
| `max.poll.interval.ms` | Maximum interval between poll calls                 |
| `max.poll.records`     | Maximum records returned by one poll                |
| `session.timeout.ms`   | Detects consumer failure through missing heartbeats |
| `enable.auto.commit`   | Enables automatic offset commits                    |

**My recommendation:** For long-running processing, use controlled polling, appropriate offset commits, and possibly pause/resume or a worker-thread architecture. Be careful with rebalances and duplicate processing.

## **Interview-ready answer**

"Kafka does not delete a message when a consumer reads it. Messages remain in the partition according to the retention policy. Within the same consumer group, a partition is assigned to only one consumer at a time, so another consumer cannot independently read that partition's events while the first consumer owns it. If the consumer crashes before committing the offset, Kafka can reassign the partition and another consumer may process the same event again. However, different consumer groups can independently consume the same event."

**One important distinction to remember:**

- Kafka message consumption ≠ message deletion.
- Kafka offset commit ≠ message deletion.
- Consumer group assignment controls which consumer reads a partition.