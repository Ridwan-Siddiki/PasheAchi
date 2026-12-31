# PasheAchi — Project Overview

## Problem

During seasonal emergencies such as urban waterlogging, winter cold waves, or localized relief drives across Dhaka wards, local NGOs, corporate CSR teams, and student volunteer clubs often coordinate through scattered chat groups and spreadsheets. This causes two recurring failures:

1. **Aid Overlap**: Multiple groups deliver the same item to one visible ward while neighboring wards receive nothing.
2. **Unverified Gaps**: Donors cannot easily see how much of a need is already pledged versus actually delivered on the ground, leading to over-pledging or missed deadlines.

## Solution

**PasheAchi** provides a single, transparent, ward-level coordination board where:

- **NGOs** post structured ward needs with item quantities, urgency levels, and deadlines.
- **Ward Coordinators** review pending requests with automated same-ward duplicate alerts before publishing them live.
- **Donors** (CSR teams and volunteer clubs) contribute partial or full pledges strictly capped to the remaining needed quantity and mark shipments as `SENT`.
- **NGOs** confirm delivery upon arrival (`DELIVERED`), immediately updating live public progress bars.
- **Public Visitors** view transparent Needed, Pledged, and Delivered totals across wards without needing an account.

## SDG 17 — Target 17.17 Alignment

Target 17.17 calls to *"encourage and promote effective public, public-private and civil society partnerships, building on the experience and resourcing strategies of partnerships."*

PasheAchi operationalizes this partnership model directly at the ward level:
- **Public / Civic Coordination**: Ward Coordinator validates needs and monitors unmet urgent gaps.
- **Private Sector (CSR)**: Corporate donors like *Apex Textiles CSR* fulfill large partial batches transparently.
- **Civil Society**: Local NGOs (*Dhaka Relief Foundation*) and student groups (*SEU Volunteer Club*) verify ground needs and complete last-mile deliveries.

## User Roles & Demo Logins

All demo accounts are pre-seeded automatically when the database is empty (passwords hashed with `BCryptPasswordEncoder`):

| Role | Organization | Email | Password | Capabilities |
|---|---|---|---|---|
| Public Visitor | *(No login)* | — | — | View live board (`/`), filter by ward/urgency, inspect live progress bars |
| `NGO` | Dhaka Relief Foundation | `ngo@pasheachi.demo` | `demo123` | Post ward needs, view duplicate alerts, confirm `SENT -> DELIVERED` receipts |
| `DONOR` | Apex Textiles CSR | `donor@pasheachi.demo` | `demo123` | Browse approved needs, make capped pledges, mark `PLEDGED -> SENT` |
| `DONOR` | SEU Volunteer Club | `club@pasheachi.demo` | `demo123` | Co-fund partial pledges alongside CSR partners, mark `PLEDGED -> SENT` |
| `COORDINATOR` | Dhaka Ward Coordination Cell | `coordinator@pasheachi.demo` | `demo123` | Review pending needs, inspect duplicate warnings, approve/reject, monitor urgent gaps |

## Simulated Elements

- **Pre-Seeded Accounts & Ward Data**: Accounts and 8 sample Dhaka ward scenarios are initialized automatically by `DataInitializer` so hackathon judges can test every role immediately without registration.
- **Delivery Verification**: Delivery confirmation is triggered by the posting NGO clicking "Confirm Delivery" rather than external courier GPS or SMS webhooks.

## Limitations

- **No Self-Registration**: Accounts are pre-seeded for hackathon demonstration; production deployment would add organization verification and onboarding.
- **No Real-Time Push / Notifications**: Status updates are reflected on page load via standard server-rendered HTML forms (no WebSockets or email/SMS alerts).
- **Single-City Ward Naming**: Wards are stored as free-text labels (e.g., `Ward 14`) rather than linked to a GIS map or official city corporation registry.
- **Duplicate Check Scope**: Duplicate detection checks exact case-insensitive matches on ward plus item name or category, rather than fuzzy NLP similarity.
