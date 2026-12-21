#!/usr/bin/env bash

echo "Compiling the NestJS Bank system within a multi-stage docker build"

docker build --pull -t pcollet/tcf-bank-service .
