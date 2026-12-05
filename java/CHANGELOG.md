# Changelog (Java)

All notable changes to the Java implementation of the Astrana Trusted Attestation Server are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html). [Versions and releases](../docs/versions.md) says what each
number means and how the versions of the three implementations relate.

## [1.0.12] - 2026-12-05

### Changed

- Spring Boot was updated from 4.1.2 to 4.2.0, with the libraries it manages. Among them, Spring Framework was updated
  from 7.0.10 to 7.1.0, Spring Security from 7.1.2 to 7.2.0, Spring Data JPA from 4.1.2 to 4.2.0, Hibernate ORM from
  7.4.13 to 7.4.15, and the MySQL driver from 9.7.0 to 26.10.0.

## [1.0.11] - 2026-11-18

### Changed

- Bouncy Castle, which OpenSAML uses, was updated from 1.86 to 1.87.

## [1.0.10] - 2026-11-03

### Changed

- Guava, which OpenSAML uses, was updated from 33.0.0 to 33.8.0, with the libraries Guava uses.

## [1.0.9] - 2026-10-27

### Changed

- Spring Boot was updated from 4.1.1 to 4.1.2, with the libraries it manages. Among them, Spring Framework was updated
  from 7.0.9 to 7.0.10, Spring Security from 7.1.1 to 7.1.2, Spring Data JPA from 4.1.1 to 4.1.2, and Hibernate ORM from
  7.4.5 to 7.4.13.

## [1.0.8] - 2026-10-16

### Security

- The embedded Tomcat web server is updated from 11.0.25 to 11.0.27. It fixes CVE-2026-77756, which affects a server
  behind a reverse proxy, and CVE-2026-86350, CVE-2026-78437 and CVE-2026-77762, which affect a server with HTTP/2
  turned on.

### Changed

- Bouncy Castle is updated from 1.85 to 1.86, and the PostgreSQL driver from 42.7.13 to 42.7.14.

## [1.0.7] - 2026-10-13

### Security

- Saving or clearing a key and removing a relationship now need the session's anti-forgery token in the `X-CSRF-TOKEN`
  header, as revoking already did. Without it a signed-in member's request is refused with HTTP 403 - Forbidden and
  changes nothing.
- The member API reads the anti-forgery token from the `X-CSRF-TOKEN` header and nowhere else. It used to accept a
  request parameter, in the query string or the request body, as well.

## [1.0.6] - 2026-10-13

### Fixed

- Behind a reverse proxy, a request whose Content-Type has a wildcard in it, such as `*/*`, is now answered like any
  other request, as on the .NET and PHP implementations, instead of being refused with HTTP 400 - Bad Request.
- A request body nested more than 64 levels deep, or that contains an escaped half of a two-part character with the
  other half missing, is now read as containing no key, as the contract sets out, so the three implementations give it
  the same answer.

## [1.0.5] - 2026-10-13

### Fixed

- The self-service page now shows the running version in its footer, linked to the Astrana releases page, so that the
  people who operate and support the server can confirm which version is running. No other page shows it.

## [1.0.4] - 2026-10-13

### Fixed

- In every language other than English, the revoke and remove buttons, the paste button, the error for an invalid key
  and the warning above the buttons now mean what the English means. The product name Astrana Trusted Attestation is now
  written as it is in English, and each language uses one word for each thing and one form of address throughout, the
  one usual in that language.
- The note on an expired relationship, the questions before revoking and before removing a relationship, and the error
  for a relationship that was never granted now name the organisation instead of saying "the organisation", and mean
  what the English means in every language.
- The question before removing a relationship now says in every language, not only in English, that only the
  organisation can grant the relationship again.

## [1.0.3] - 2026-10-10

### Fixed

- With no SAML signing key configured, a logout request from the identity system is now answered with HTTP 404 - Not
  Found, and the member stays signed in, instead of the server signing the member out and then failing with HTTP 500 -
  Internal Server Error.
- With no SAML signing key configured, the server's metadata no longer offers single logout, even with the single logout
  address set.

## [1.0.2] - 2026-10-10

### Fixed

- A SAML logout request from the identity system that has expired is now refused, and the member stays signed in,
  instead of signing the member out.

## [1.0.1] - 2026-10-08

### Fixed

- Sign-in over OpenID Connect now always asks for the `openid`, `profile` and `email` scopes, as the .NET and PHP
  implementations do, so the `scope` setting no longer needs to list them.

## [1.0.0] - 2026-10-05

### Added

- First release of the Java implementation. It includes:
  - An attestation endpoint that tells anyone holding an attestation key, without signing in, whether the key is
    registered and whether its relationship is active, revoked or expired.
  - A self-service page where members sign in through the organisation's own sign-in system, over OpenID Connect or
    SAML, to register their keys.
  - A public manifest describing the organisation, in each language it offers.
  - Support for PostgreSQL, MySQL and SQL Server, with relationships granted from the organisation's own systems.
  - Pages in 57 languages, in light and dark, built to the Web Content Accessibility Guidelines (WCAG) 2.1 AA.
