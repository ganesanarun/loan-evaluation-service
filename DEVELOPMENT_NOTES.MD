## Overall Approach

The overall approach to development is to follow my version
of [hexagonal](https://medium.com/@ganesan.arunachalam91/why-and-how-i-write-hexagonal-business-function-9dd2c4106cae)
architecture. The idea is to have a clear separation of concerns between the different layers of the application and to
have a clear contract between the layers. This allows for better maintainability, testability, and scalability.

* Will follow a contract-first development approach as well.
* Will use TDD as much as possible, but will not be dogmatic about it. Will use it as a tool to help me write better
  code, not as a rule to follow blindly.

## Design Decisions

### Loan Application:

* Nothing in a loan application request is unique identifying an applicant, from my classmate from my village, has
  the same name as me, and age. Other fields like monthly income, loan amount, employment type, credit score could
  change over time. so, we will treat the loan application as an aggregate root and store each loan application as a
  separate entity in the database.

## Assumptions

* The loan evaluation process is probably designed to be a non-biased process, that's why not having any unique
  identifying information about the applicant in the loan application request. So, this service could be used at the end
  of the loan application process, where the applicant has already provided all the necessary information and the loan
  application has been created in the system.

* Assuming another system which calculates the credit score of the applicant, and it changes based on the number of
  applications/active loans as well, hence the credit score could help us to determine the risk of the applicant,
  even though the loan evaluation service does not have any unique identifying information about the applicant.

* The loan application process is a synchronous process, meaning that the applicant will wait for the decision to be
  made before proceeding with the next steps. This is a simplifying assumption, as in reality, the process could be
  asynchronous, with the applicant receiving notifications about the status of their application.

* EMI Threshold: 60% vs 50%; The assignment contains a conflict, Section 3 (Eligibility Rules) states
  "Reject if EMI > 60% of monthly income", while Section 6 (Offer Generation) states "Offer is valid only if EMI ≤ 50%".
  The implementation uses **60%** as defined in the primary eligibility rules section, and the rejection reason code
  (`EMI_EXCEEDS_60_PERCENT`) reflects this.

## Trade-offs

* Right now, included h2 database for simplicity, which could be easily replaced with another database in the future.
* Flat entity vs normalized schema Applicant and loan fields are flattened into `loan_application` rather than split
  into separate tables. For an audit-oriented read use case, a single-row-per-application layout
  is simpler to query and avoids joins. The trade-off is some column density on the table.
* Because of the time constraints, I have not implemented schema migration or complete audit.
* From the commits, you can see that writing tests at controller level without mocking the service layer allows me to
  refactor the service layer without having to change the tests. However, if complex business logic required
  having more tests at the domain level, would write more tests at the domain level as well when needed.
* Using jakarta validations for validating the input request, which is a simple and effective way to ensure that the
  input data is valid before processing it. The trade-off is that it may not be as flexible as writing custom validation
  logic, but it is sufficient for the current requirements except handling the invalid enum values, which is throwing
  a `400 Bad Request` with a generic error message.

## Future Improvements

* Identifying the duplicate loan applications, at least on the same day, to prevent abuse of the system. This could be
  done by using a combination of fields like name, age, monthly income, loan amount, employment type, and credit score
  to create a hash of the application and check for duplicates.

* Implementing a more sophisticated loan evaluation algorithm, which could take into account more factors and use
  dynamic premiums fetched from the database, instead of both hard coded premium types and values.

* Will add jacoco for code coverage to prove that the tests are covering the code well and to identify any gaps in the
  test coverage.

* Structured logging with correlation IDs to make it easier to trace the flow of a loan application through the system
  and to debug any issues that may arise.

* Implement the robust config table to store the EMI threshold and the premium types and values instead of hardcoding
  them in the code, which would allow for more flexibility and easier maintenance in the future.
  And allow capturing the history of changes to these values for audit purposes as well.

* Implementing a more robust audit mechanism to capture decisions made.

* Expose the other endpoints for fetching the loan application status and the offer details, which would allow the
  applicant to check the status of their application and the details of the offer if they are eligible.

* Making the loan evaluation process asynchronous, which would allow for better scalability and a better user experience
  when the evaluation process takes longer than expected.

* Write custom serializers/deserializers for handling the invalid enum values in the request to return a more specific
  error message indicating which field has the invalid value and what the valid values are. This would improve the user
  experience and make it easier for clients to correct their requests.

* Implementing the flyway for database schema migration, which would allow for better management of database changes and
  ensure that the database schema is always in sync with the application code.

* Use mapstruct for mapping between the DTOs and the domain entities, which would reduce boilerplate code and improve
  maintainability.