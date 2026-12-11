## Resolved by reading the source
- "nothing in the extracted facts starts this program ...": confirmed unreferenced. No JCL member, procedure,
  scheduler entry, CSD definition, script or other program names it: `rg -n -i CBTRN01C legacy` returns only lines of
  `app/cbl/CBTRN01C.cbl` itself.

## Still unknown
- "DD name DALYTRAN is not resolved ...", "DD name XREFFILE ...", "DD name ACCTFILE ...": no job runs CBTRN01C, so no
  JCL binds its DD names (`app/cbl/CBTRN01C.cbl:29`, `:40`, `:52`) to datasets. Looked for: any step with
  `PGM=CBTRN01C` or a launcher naming it; none. The same three DD names are bound in job POSTTRAN for program
  CBTRN02C (`app/jcl/POSTTRAN.jcl:30-31`, `:32-33`, `:39-40`, to AWS.M2.CARDDEMO.DALYTRAN.PS,
  CARDXREF.VSAM.KSDS and ACCTDATA.VSAM.KSDS). That is a hint about what CBTRN01C would read if it were run, not
  evidence of what it reads.
