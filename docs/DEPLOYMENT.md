# CHIRP Deployment Plan

**Status:** Planned architecture; production scripts/configuration are not yet implemented.

## Goals
Provide a reproducible self-hosted environment that can later support managed hosting. Keep the initial stack small and observable. Never expose internal databases or caches to the public internet.

## Initial services
- TLS reverse proxy.
- CHIRP API and WebSocket signaling.
- PostgreSQL.
- Redis.
- WebRTC SFU.
- TURN relay.
- Metrics and structured logs.
- Scheduled database backup.

Exact SFU and TURN versions/configuration must be selected and tested before deployment.

## Host requirements
The eventual guide must state supported Linux distributions, CPU/RAM recommendations, disk sizing, public ports, UDP requirements and bandwidth assumptions. Capacity planning must use concurrent participants and relay ratio, not registered-user count alone.

## Configuration
Provide .env.example with variable names and safe placeholders only. Configuration categories include public URLs, database and Redis connections, authentication/session secrets, media URL and credentials, TURN hostname/credentials, push credentials, billing verification and observability endpoints.

Never commit real credentials, signing keys, private keys, service-account JSON or populated production environment files.

## Installation workflow
The eventual installer should:
1. Check OS, architecture, Docker and Compose prerequisites.
2. Create protected configuration and data directories.
3. Generate or securely request secrets.
4. Validate configuration before startup.
5. Configure firewall guidance and TLS.
6. Start services with health checks.
7. Apply database migrations.
8. Verify API, database, Redis, SFU and TURN health.
9. Print endpoints and next steps without exposing secrets.

Installer must be idempotent and must not overwrite existing user data or production secrets.

## Operations
Provide install, update, health-check, backup, restore, rollback, log-inspection, credential-rotation and disaster-recovery procedures. Backups must be encrypted, access-controlled and periodically restored in a test environment.

## Network and security
Serve API/signaling over TLS. Configure documented media ports. Use authenticated, time-limited TURN credentials. Restrict PostgreSQL and Redis to private networks. Apply firewall rules and rate limits. Keep admin endpoints private or strongly authenticated. Monitor bandwidth and relay utilization.

## Scaling
Scale API/signaling horizontally after session state and coordination are externalized. Scale SFU/media nodes by concurrent participants, packet rate, CPU and egress bandwidth. Plan region-aware placement, TURN capacity and graceful media-node draining.

## Production checklist
- [ ] TLS and domain verified.
- [ ] Secrets generated and stored securely.
- [ ] Database migrations tested.
- [ ] Backup and restore tested.
- [ ] API and media health checks verified.
- [ ] TURN relay tested from restrictive networks.
- [ ] Monitoring and alerts configured.
- [ ] Firewall/access controls reviewed.
- [ ] Upgrade and rollback tested.
- [ ] Privacy, retention and incident procedures published.
