package io.kestra.core.models.tasks;

/**
 * Strategy applied for tag-based Worker Queue routing.
 *
 * <p>The fallback covers two distinct conditions:
 * <ol>
 *   <li><b>No queue matches the tags</b> (resolution time): a missing queue is a
 *       configuration error. {@link #FAIL}, {@link #WAIT}, and {@link #CANCEL} all
 *       surface the error by throwing {@code NoMatchingWorkerQueueException} — waiting
 *       indefinitely or cancelling against a non-existent queue would mask a typo or
 *       a deleted queue. Only {@link #IGNORE} drops the tag requirement and routes to
 *       the global default Worker Queue.</li>
 *   <li><b>Queue exists but no worker is currently subscribed</b> (executor /
 *       trigger publisher): {@link #FAIL} fails the job, {@link #CANCEL} cancels it,
 *       and {@link #WAIT} holds it until a worker subscribes. {@link #IGNORE} does
 *       not apply at this stage.</li>
 * </ol>
 *
 * <p>Carried on {@link WorkerSelector} to configure the resolver, and on
 * {@link io.kestra.core.runners.WorkerQueueRouting} when surfacing a matched routing
 * to the executor / trigger publisher.
 *
 * <p>Note: {@link #IGNORE} is a resolution-time directive only — the resolver consumes
 * it. It will never appear on a resolved {@code WorkerQueueRouting.fallback}.
 */
public enum WorkerQueueFallback {
    /**
     * Throw {@code NoMatchingWorkerQueueException} when no queue matches the tags, and
     * fail the job when a matched queue has no worker subscribed.
     */
    FAIL,
    /**
     * Throw {@code NoMatchingWorkerQueueException} when no queue matches the tags
     * (waiting for a non-existent queue is meaningless), and hold the job until a
     * worker subscribes when a matched queue has no worker available.
     */
    WAIT,
    /**
     * Throw {@code NoMatchingWorkerQueueException} when no queue matches the tags
     * (cancelling against a non-existent queue is meaningless), and cancel the job
     * when a matched queue has no worker subscribed.
     */
    CANCEL,
    /**
     * Drop the tag requirement and route to the default Worker Queue when no queue
     * matches. Resolution-time directive only — has no effect on a matched queue.
     */
    IGNORE
}
