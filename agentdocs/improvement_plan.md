# JawaStats Improvement Plan

## Overview
This document outlines the roadmap for improving the JawaStats project, transforming it from a prototype into a functional, self-hosted web analytics tool.

---

## 🏆 Priority 1: Foundation & Core Functionality
*These changes are critical for the application to be usable outside of development.*

### 1. Persistent Storage (Database)
- **Problem**: Currently, all data is held in-memory. A restart or page refresh loses all statistics.
- **Solution**: Should be found.
- **Benefit**: Persist historical data, enable "vs last week" comparisons, and allow log re-processing without restarting the app.

### 2. Externalize Configuration
- **Problem**: Log paths, JDK versions, and other settings are hardcoded in `pom.xml` and Java files.
- **Solution**: Move all mutable settings to `application.properties` or `application.yml`.
- **Benefit**: Makes the application deployable to any environment.

### 3. Fix Build Configuration ✅ Done
- **Problem**: `pom.xml` referenced `boutique.Boutique` as the main class, but the actual class is `root.JawaStats`.
- **Solution**: Updated `mainClass` in `spring-boot-maven-plugin` configuration.
- **Benefit**: Allows the project to build a runnable JAR.

---

## 📊 Priority 2: Feature Parity with AWStats
*Implementing the core analytics features missing from the current port.*

### 4. Browser & OS Detection
- **Implementation**: Parse `User-Agent` strings to identify browsers, versions, and operating systems.
- **Benefit**: Provides insights into the technology landscape of visitors.

### 5. Search Engine & Keyword Tracking
- **Implementation**: Detect referers from major search engines (Google, Bing, DuckDuckGo) and extract search queries.
- **Benefit**: Shows how users find the site and what they are looking for.

### 6. Geographic Statistics (GeoIP)
- **Implementation**: Integrate a GeoIP library (e.g., MaxMind) to resolve IP addresses to countries/cities.
- **Benefit**: Adds "Domains/Countries" and "Regions/Cities" reports.

### 7. Robot/Bot Classification
- **Implementation**: Expand the basic bot detection to categorize crawlers (Googlebot vs. scrapers) using a signature list.
- **Benefit**: Separates real human traffic from automated noise.

### 8. Session Tracking
- **Implementation**: Group requests into sessions based on inactivity gaps (e.g., 30 minutes).
- **Benefit**: Calculate average session duration, bounce rate, and entry/exit pages.

---

## 🎨 Priority 3: UX & Usability
*Improving the user experience and interaction with the dashboard.*

### 9. Date Range Filtering
- **Implementation**: Wire up the existing `FilterService` to the UI, allowing users to select custom date ranges.
- **Benefit**: Users can analyze specific periods rather than being stuck with the current year.

### 10. Export Functionality
- **Implementation**: Add buttons to export reports as CSV or JSON.
- **Benefit**: Allows users to analyze data in external tools like Excel or Python.

### 11. Live Dashboard (Real-time Updates)
- **Implementation**: Use Server-Sent Events (SSE) or WebSockets to push new data to the UI.
- **Benefit**: Shows current visitor counts and live activity without manual refresh.

### 12. Responsive Design
- **Implementation**: Ensure the Materialize CSS layout is fully mobile-friendly.
- **Benefit**: Usable on tablets and phones.

---

## ⚡ Priority 4: Performance & Reliability
*Optimizing the system for production use.*

### 13. Incremental Log Processing
- **Implementation**: Use `java.nio.file.WatchService` to monitor the log file and process only new lines.
- **Benefit**: Drastically reduces CPU usage and latency compared to re-parsing the entire file on every request.

### 14. Caching Layer
- **Implementation**: Cache aggregated results per time period (e.g., "This Week's Report").
- **Benefit**: Speeds up page loads for frequently accessed reports.

### 15. Log Rotation Handling
- **Implementation**: Detect when the log file is rotated (new file created) and switch processing to the new file.
- **Benefit**: Prevents errors or missed data during log rotation events.

---

## 🧩 Priority 5: Architecture & Future-Proofing
*Structural improvements to support growth.*

### 16. REST API Layer
- **Implementation**: Expose statistics via REST endpoints (e.g., `GET /api/overview?year=2024`).
- **Benefit**: Enables third-party integrations (Grafana, mobile apps) without scraping HTML.

### 17. Plugin System for Log Formats
- **Implementation**: Abstract the log parser to support multiple formats (Nginx, Apache, Caddy).
- **Benefit**: Increases the potential user base.

---

## 🚀 Quick Wins (Low Effort, High Value)

1. **Fix POM Main Class**: Update `boutique.Boutique` to `root.JawaStats`.
2. **Use Java Records**: Convert immutable models (like `CaddyLog` inner classes) to records.
3. **Add "Last Updated" Timestamp**: Show when the report was last refreshed.
4. **CSS Variables for Colors**: Replace hardcoded hex colors in `ReportService` with CSS variables.
5. **Add Missing Dependencies**: Ensure `lombok` and `jte` are correctly configured in the build.

---

## Recommended Starting Point

1. **Fix the POM** (Builds the project).
2. **Externalize Config** (Makes it configurable).
3. **Add file system based persistence** (Makes data survive restarts).
4. **Implement File Watching** (Optimizes performance).
5. **Add Browser/OS Detection** (Fills biggest feature gap).