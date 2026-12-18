# Dawson Soergel's Individual Project

## Problem Statement
For decades, recreational anglers have relied on personal notebooks,
mental notes, or basic smartphone logs to track their successful fishing
trips and lure choices. While keeping track of what bait or lure caught
a specific species of fish is useful, experienced anglers know that
environmental conditions, such as barometric pressure trends, water clarity,
ambient temperature, and wind velocity are often the primary drivers of fish
feeding behavior.

Currently, anglers who want to analyze their catch history against atmospheric
data must manually look up past weather records or cross-reference separate
weather apps at the time of their catch. This process is time-consuming, prone
to missing data, and makes it difficult to spot subtle meteorological patterns
over time.

The Angler Catch Log & Weather Sync application solves this problem by
providing a centralized web platform where fishermen can quickly log details
about their catches. By integrating directly with a real-time meteorological
API, the application automatically fetches and attaches localized atmospheric
conditions to each catch entry, enabling anglers to recognize environmental
patterns and optimize future fishing outings.

## Project Technologies/Techniques

* Security/Authentication
  * AWS Cognito (Managed Login / OAuth 2.0 Authorization Code Flow)
* Database
  * MySQL 8.0.16 (Amazon RDS)
* ORM Framework
  * Hibernate 6.4.3.Final
* Dependency Management
  * Apache Maven
* Web Services consumed using Java
  * Xweather Conditions API (current & historical weather lookup via `XweatherClient`)
      * Weather data [Powered by Vaisala Xweather](https://www.xweather.com/).
  * Jersey (JAX-RS Client)
  * Jackson (JSON parsing/mapping)
* Front End
  * JSP (JavaServer Pages)
  * JSTL (JavaServer Pages Standard Tag Library)
  * Bootstrap 5.3.3 (CSS)
* Data Validation
  * HTML5 / Bootstrap front-end form validation
* Logging
  * Log4J2
* Hosting
  * AWS Elastic Beanstalk (Tomcat 9 with Corretto 17, Amazon Linux 2023)
  * AWS CloudFront (HTTPS termination & reverse proxy)
  * AWS RDS (MySQL)
  * AWS Cognito
* Unit Testing
  * JUnit 5 (DAO & CRUD tests using `cleandb.sql`)
* IDE
  * IntelliJ IDEA

## Design

* [User Stories](DesignDocuments/userStories.md)
* [Screen Design](DesignDocuments/Screens.md)

## Demo Video

* [Watch the completed application demo](https://youtu.be/upxkXjZytvw)

## Time Log

* [Time Log](timeLog.md)
