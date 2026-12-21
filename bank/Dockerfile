# syntax=docker/dockerfile:1

FROM node:26.15-alpine3.24 AS base
WORKDIR /usr/src/app

########################
# Dependencies for building

FROM base AS dependencies
COPY --chown=node:node package.json package-lock.json ./
# The npm cache persists in BuildKit without becoming part of the image layer.
RUN --mount=type=cache,target=/root/.npm npm ci

############################
# Production-only dependencies

FROM base AS production-dependencies
COPY --chown=node:node package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci --omit=dev

####################
# Application build

FROM dependencies AS build
COPY --chown=node:node . .
RUN npm run build

####################
# Production runtime

FROM gcr.io/distroless/nodejs26-debian13:nonroot AS prod
WORKDIR /app
ENV NODE_ENV=production

COPY --chown=nonroot:nonroot --from=production-dependencies /usr/src/app/node_modules ./node_modules
COPY --chown=nonroot:nonroot --from=build /usr/src/app/dist ./dist
COPY --chown=nonroot:nonroot docker-healthcheck/healthcheck.js .

USER nonroot
EXPOSE 9090
CMD ["dist/main.js"]
