package org.carddemo.batch.schedule;

/**
 * One job of a chain of the schedulers: what the scheduler orders, guards and reports. The same job name in another
 * folder, under another schedule id, or at another place of a script is another node (unit batch-schedule).
 *
 * @param id     unique among every chain; also the name of the Spring Batch job that guards its instances
 *               ({@link NodeGuard}): {@code controlm-1/CLOSEFIL}, {@code ca7-2/CLOSEFIL1.031@219},
 *               {@code full-batch/TRANBKP@55}
 * @param chain  the id of its chain ({@link Chain#id()})
 * @param job    the job name the scheduler gives it ({@code CLOSEFIL1})
 * @param member the JCL member it runs, a job of {@code Jobs} ({@code CLOSEFIL})
 * @param source where the scheduler defines it
 */
public record Node(String id, String chain, String job, String member, String source) {
}
