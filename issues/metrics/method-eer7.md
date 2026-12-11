# Method agent: the FTP server of `ExternalEdgesIT` (EER6, EER7)

One Opus agent, started by the orchestration on 2 Dec at 23:55Z, in its own clone. It found why the FTP container
of the test of #45 died on GitHub (vsftpd as PID 1, SIGSEGV on reaping an orphan), fixed the container setup
(`withInit(true)`) and proved it with five green runs in a row. Pull request #189, merged at `d58cd49`.
Decisions EER6 and EER7 in `decision-log.md`. About 100 minutes, most of them waiting for seven runs of the checks.

Cost of the agent, from its transcript (`run_metrics.py session-agents`): 4.55 USD, 61 requests, 6015 s. The metrics file next to this note holds only the 0.3 s of the filing step: `attach` refused to overwrite it.
