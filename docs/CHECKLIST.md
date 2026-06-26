# eCommerce Application Checklist

## Authentication and Authorization

- [x] Project is organized in git-ready Spring Boot structure.
- [x] `.gitignore` excludes build output, IDE metadata, logs, and local files.
- [x] User registration validates password length.
- [x] User registration validates password confirmation.
- [x] User passwords are stored with BCrypt.
- [x] Login authenticates username/password.
- [x] Login returns JWT in the `Authorization: Bearer ...` response header.
- [x] JWT is required for user profile, cart, and purchase history endpoints.
- [x] Cart and order endpoints resolve data from the authenticated user only.

## Tests and Coverage

- [x] Integration tests cover public registration and login.
- [x] Integration tests cover protected endpoint rejection without JWT.
- [x] Integration tests cover invalid password, password mismatch, duplicate username, and empty cart.
- [x] Integration tests cover cart and order isolation between users.
- [x] JaCoCo is configured with a 60% minimum coverage rule.

## Metrics, Dashboards, and Alerts

- [x] Logs `CreateUser` successes.
- [x] Logs `CreateUser` failures.
- [x] Logs exceptions.
- [x] Logs order request successes.
- [x] Logs order request failures.
- [x] Splunk index/source type guidance is included.
- [x] Dashboard-ready SPL queries are included.
- [x] Alert query and setup instructions are included.
- [ ] Add local screenshots from Splunk query results and alert setup after running Splunk.

## CI/CD

- [x] Jenkinsfile builds, tests, checks coverage, packages, and builds Docker image.
- [x] Dockerfile is included.
- [x] docker-compose includes app and Splunk services.
- [ ] Add local screenshot or logs from a successful Jenkins run after connecting this repo to Jenkins.

## Submission

- [x] Project folder name matches the enunciado: `eCommerce Application`.
- [ ] Zip the entire repo after screenshots/logs are added.
