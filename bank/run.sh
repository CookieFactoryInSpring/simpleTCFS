#!/usr/bin/env bash

# Running the image as
#  - removing the container after exit,
#  - detached (-d),
#  - binding localhost:9090 to container:9090
docker run --rm -d -p 9090:9090 pcollet/tcf-bank-service

# to stop: docker stop ID
# The distroless production image deliberately has no shell. Use a debug image when one is needed.
# to attach to the container: docker attach ID (^P ^Q to detach)
