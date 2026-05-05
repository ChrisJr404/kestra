package io.kestra.core.services;

import java.util.Optional;

import io.kestra.core.exceptions.NoMatchingWorkerQueueException;
import io.kestra.core.models.flows.FlowInterface;
import io.kestra.core.runners.WorkerQueueRouting;
import io.kestra.core.runners.WorkerJob;

import io.micronaut.context.annotation.Requires;
import io.micronaut.context.annotation.Secondary;
import jakarta.inject.Singleton;

/**
 * Service that resolves the target Worker Queue for a Worker Job.
 *
 * <p>Worker Queue routing is an Enterprise Edition feature. The OSS distribution provides
 * a {@link Noop} implementation that always returns no routing (i.e. all jobs run on
 * the global default queue); EE supplies the real resolver.
 */
public interface WorkerQueueService {
    
    /**
     * Resolves the target Worker Queue routing for a Worker Job.
     *
     * <p>Resolution walks the task → trigger → flow → namespace → tenant levels and
     * stops at the first match. At each level, {@code workerSelector} (tags) drives
     * the routing decision.
     *
     * @param flow      the flow that owns the job
     * @param workerJob the worker job (task or trigger) being routed
     * @return the resolved {@link WorkerQueueRouting}, or {@link Optional#empty()} when
     *         no routing is configured (the job will run on the global default queue)
     * @throws NoMatchingWorkerQueueException when {@code workerSelector.tags} declare a routing
     *         requirement that cannot be satisfied by any existing Worker Queue and the
     *         configured fallback is FAIL, WAIT, or CANCEL — a missing queue is a
     *         configuration error.
     */
    Optional<WorkerQueueRouting> resolveWorkerQueueForJob(FlowInterface flow, WorkerJob workerJob) throws NoMatchingWorkerQueueException;

    /**
     * No-op implementation used in OSS when no other {@link WorkerQueueService} bean is
     * registered. Always reports "no routing" so jobs fall through to the global default
     * queue.
     */
    @Singleton
    @Requires(missingBeans = WorkerQueueService.class)
    @Secondary
    class Noop implements WorkerQueueService {

        @Override
        public Optional<WorkerQueueRouting> resolveWorkerQueueForJob(FlowInterface flow, WorkerJob workerJob) {
            return Optional.empty();
        }
    }
}
