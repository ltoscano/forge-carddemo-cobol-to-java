# Reference COBOL compiler: GnuCOBOL 3.2 from Debian trixie, on the digest-pinned base of the stack (section 5.1).
# Used to produce reference vectors (what a COBOL field holds after a store), never by the product.
ARG BASE=debian:latest
FROM ${BASE}
RUN apt-get update \
    && apt-get install -y --no-install-recommends gnucobol3=3.2-3 \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --uid 10001 --create-home cobol
USER 10001
WORKDIR /work
ENTRYPOINT ["cobc"]
CMD ["--version"]
