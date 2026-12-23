# FinFlow – Financial Transaction Management System

A sample Java codebase for testing static dependency analysis. It has no external libraries or database, and no `main` method.

Compile: `javac -d out $(find src -name '*.java')`

## Classes

25 types: 23 concrete classes, 1 abstract class (`BaseSecurityService`) and 1 interface (`PaymentGateway`).

- **model**: Account, Beneficiary, Payment, Transaction, User
- **service**: AccountService, NotificationService, PaymentService, TransactionService, UserService
- **repository**: AccountRepository, TransactionRepository, UserRepository
- **controller**: PaymentController, TransactionController, UserController
- **payment**: CardPaymentGateway, PaymentGateway, UpiPaymentGateway
- **notification**: EmailNotifier
- **security**: AuthenticationService, AuthorizationService, BaseSecurityService
- **utility**: AuditLogger, TransactionValidator

## Circular dependencies

1. `TransactionService → PaymentService → TransactionService`. `PaymentService` receives its side by constructor, `TransactionService` by setter.
2. `UserService → AccountService → NotificationService → UserService`. `UserService` gets `AccountService` by setter, the other two use constructors.

These are the only two strongly connected components with more than one type.

## Metrics

**81 dependencies.** Each is a distinct source → target pair where the source code names the target type (fields, parameters, return types, locals, `new`, `extends`, `implements`). Imports, strings and self-references are not counted.

Bytecode tools such as `jdeps` report 85 pairs, because they also see types used without being named.

Ca = direct dependents, Ce = direct dependencies, I = Ce / (Ca + Ce), Impact = direct and indirect dependents.

| Type | Ca | Ce | I | Impact |
|---|---|---|---|---|
| User | 15 | 0 | 0.00 | 23 |
| Account | 11 | 1 | 0.08 | 17 |
| TransactionService | 3 | 9 | 0.75 | 3 |
| AuditLogger | 10 | 0 | 0.00 | 13 |
| AccountService | 4 | 5 | 0.56 | 7 |
| Payment | 7 | 2 | 0.22 | 8 |
| PaymentService | 1 | 8 | 0.89 | 3 |
| PaymentController | 0 | 8 | 1.00 | 0 |
| AuthenticationService | 3 | 4 | 0.57 | 3 |
| Transaction | 6 | 1 | 0.14 | 10 |
| TransactionController | 0 | 7 | 1.00 | 0 |
| UserService | 2 | 5 | 0.71 | 7 |
| AuthorizationService | 2 | 4 | 0.67 | 2 |
| NotificationService | 2 | 4 | 0.67 | 7 |
| TransactionValidator | 2 | 3 | 0.60 | 4 |
| BaseSecurityService | 2 | 2 | 0.50 | 5 |
| Beneficiary | 3 | 1 | 0.25 | 9 |
| PaymentGateway | 3 | 1 | 0.25 | 6 |
| UserController | 0 | 4 | 1.00 | 0 |
| AccountRepository | 1 | 2 | 0.67 | 8 |
| CardPaymentGateway | 0 | 3 | 1.00 | 0 |
| TransactionRepository | 1 | 2 | 0.67 | 4 |
| UpiPaymentGateway | 0 | 3 | 1.00 | 0 |
| UserRepository | 2 | 1 | 0.33 | 9 |
| EmailNotifier | 1 | 1 | 0.50 | 8 |

## Full dependency list (expected analyzer output)

- `Account` → User
- `AccountRepository` → Account, User
- `AccountService` → Account, AccountRepository, AuditLogger, NotificationService, User
- `AuditLogger` → (none)
- `AuthenticationService` → AuditLogger, BaseSecurityService, User, UserRepository
- `AuthorizationService` → Account, AuditLogger, BaseSecurityService, User
- `BaseSecurityService` → AuditLogger, User
- `Beneficiary` → User
- `CardPaymentGateway` → AuditLogger, Payment, PaymentGateway
- `EmailNotifier` → User
- `NotificationService` → AuditLogger, EmailNotifier, User, UserService
- `Payment` → Beneficiary, Transaction
- `PaymentController` → Account, AccountService, AuthenticationService, AuthorizationService, Beneficiary, Payment, TransactionService, User
- `PaymentGateway` → Payment
- `PaymentService` → AuditLogger, NotificationService, Payment, PaymentGateway, Transaction, TransactionService, TransactionValidator, User
- `Transaction` → Account
- `TransactionController` → Account, AccountService, AuthenticationService, AuthorizationService, Transaction, TransactionService, User
- `TransactionRepository` → Account, Transaction
- `TransactionService` → Account, AccountService, AuditLogger, Beneficiary, Payment, PaymentService, Transaction, TransactionRepository, TransactionValidator
- `TransactionValidator` → Account, Payment, Transaction
- `UpiPaymentGateway` → AuditLogger, Payment, PaymentGateway
- `User` → (none)
- `UserController` → Account, AuthenticationService, User, UserService
- `UserRepository` → User
- `UserService` → Account, AccountService, AuditLogger, User, UserRepository

## Topological order

Each cycle is collapsed into one node. Every level depends only on lower levels.

- **Level 0**: AuditLogger, User
- **Level 1**: Account, BaseSecurityService, Beneficiary, EmailNotifier, UserRepository
- **Level 2**: AccountRepository, AuthenticationService, AuthorizationService, Transaction
- **Level 3**: Payment, TransactionRepository, [AccountService + NotificationService + UserService]
- **Level 4**: PaymentGateway, TransactionValidator, UserController
- **Level 5**: CardPaymentGateway, UpiPaymentGateway, [PaymentService + TransactionService]
- **Level 6**: PaymentController, TransactionController

## Ideas for testing

- **Impact analysis:** change `User` (widest reach) and compare with `EmailNotifier` (one direct dependent, several indirect).
- **Cycle breaking:** replace `UserService` in `NotificationService` with `UserRepository`.
- **Consolidation:** merge `UpiPaymentGateway` with `CardPaymentGateway`, or `PaymentController` with `TransactionController`, which share most dependencies.
