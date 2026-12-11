/**
 * Module batch (application): the jobs of the legacy as Spring Batch jobs ({@link org.carddemo.batch.BatchJobs}),
 * read once from their JCL ({@link org.carddemo.batch.jcl.Jobs}) and run step by step by
 * {@link org.carddemo.batch.runner.JobRunner}, with the utilities they use ({@code org.carddemo.batch.utility}) and
 * the catalog of their datasets ({@code org.carddemo.batch.dataset}).
 */
package org.carddemo.batch;
