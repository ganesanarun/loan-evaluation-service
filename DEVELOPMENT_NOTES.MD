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

## Trade-offs

* Right now, included h2 database for simplicity, which could be easily replaced with another database in the future.

## Future Improvements

* Identifying the duplicate loan applications, at least on the same day, to prevent abuse of the system. This could be
  done by using a combination of fields like name, age, monthly income, loan amount, employment type, and credit score
  to create a hash of the application and check for duplicates.

* Implementing a more sophisticated loan evaluation algorithm, which could take into account more factors and use
  dynamic premiums fetched from the database, instead of both hard coded premium types and values.