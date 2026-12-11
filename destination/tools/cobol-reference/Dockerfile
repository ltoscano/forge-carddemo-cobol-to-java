# Reference COBOL compiler: GnuCOBOL 3.2 from Debian trixie, on the digest-pinned base of the stack (section 5.1).
# Used to produce reference vectors (what a COBOL field holds after a store), never by the product.
FROM debian:trixie-slim@sha256:8aa5a7bf5a1955bddbe7d74fcdd0b91ab30e74362a8b73af672b0481b35b44a0
RUN apt-get update \
    && apt-get install -y --no-install-recommends gnucobol3=3.2-3 \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --uid 10001 --create-home cobol
USER 10001
WORKDIR /work
ENTRYPOINT ["cobc"]
CMD ["--version"]
