# \# **NDAGANI AGROVET POINT-OF-SALE SYSTEM**

# 

# ACSC 332 CAT 1 – Desktop Application Development, Chuka University

Name   : WANNJIRU GIDEON KURIA 
RegNo  : EB3/80308/24
===

# A desktop system for an agrovet shop with three programs sharing one MySQL database:

# 

# \- \*\*JavaFX point-of-sale client\*\* – cashiers and supervisors sell goods and accept cash or M-Pesa.

# \- \*\*Swing back office\*\* – the administrator manages the product catalogue and views the daily sales report.

# \- \*\*RMI head-office service\*\* – sends price updates to the shop and collects the shop's daily total.

# 

# \## Architecture

# 

# ```

# &#x20; +------------------------+        +---------------------------+

# &#x20; |  JavaFX POS client     |        |  Swing back office        |

# &#x20; |  login, sales, sync    |        |  products, daily report   |

# &#x20; |  (view, viewmodel)     |        |  (backoffice)             |

# &#x20; +-----------+------------+        +-------------+-------------+

# &#x20;             |                                   |

# &#x20;             |        data access objects (JDBC, PreparedStatement)

# &#x20;             +----------------+------------------+

# &#x20;                              |

# &#x20;                     +--------v---------+

# &#x20;                     |  MySQL 8.4       |

# &#x20;                     |  ndagani\_pos     |

# &#x20;                     +------------------+

# 

# &#x20; JavaFX client --- RMI (port 1099) --->  Head-office server

# &#x20; (Sync menu: fetch price updates, send the daily total)

# ```

# 

# Packages (all under `com.ndagani.pos`):

# 

# | Package | Purpose |

# |---|---|

# | `model` | Domain classes: User, Product, Sale, SaleItem, Payment, CashPayment, MpesaPayment, Receipt |

# | `dao` | DAO interfaces and JDBC implementations, connection settings from `db.properties` |

# | `viewmodel` | `PosViewModel` and the cart (MVVM) |

# | `view` | JavaFX screens and controllers (login, main window, sales) |

# | `backoffice` | Swing back-office application |

# | `rmi` | Head-office service, server and the client used for synchronising |

# | `security` | PBKDF2 password hashing |

# 

# \## Requirements

# 

# \- JDK 17 or later (developed with JDK 27)

# \- Apache Maven (built into NetBeans)

# \- MySQL 8 (developed with MySQL 8.4.13)

# \- NetBeans or IntelliJ IDEA

# 

# JavaFX and the MySQL driver (Connector/J) are downloaded by Maven from `pom.xml`, so an internet connection is needed for the first build.

# 

# \## Setup

# 

# 1\. \*\*Create the database.\*\* From the repository folder, start the MySQL client as an administrator and run the script:

# &#x20;  ```

# &#x20;  mysql -u root -p

# &#x20;  source pos-system/schema.sql

# &#x20;  ```

# &#x20;  The script creates the database `ndagani\_pos`, its four tables, 16 sample products in 4 categories, one user for each role, and a limited MySQL account named `ndagani\_app`.

# 2\. \*\*Check `pos-system/src/main/resources/db.properties`.\*\* It holds the connection settings. The port is \*\*3307\*\* because the development laptop also runs an older MySQL 8.0 on 3306. If your MySQL uses the default port, change `3307` to `3306`.

# 3\. \*\*Open the project.\*\* In NetBeans choose File → Open Project and select the `pos-system` folder. Run \*\*Clean and Build\*\*.

# 

# \## Running the three programs

# 

# | Program | Start it by |

# |---|---|

# | JavaFX client | right-click `PosSystem.java` → Run File |

# | Swing back office | right-click `BackOfficeApp.java` → Run File, or log in as admin and choose Administration → Open Back Office |

# | Head-office server | right-click `HeadOfficeServer.java` → Run File (it must be running before Sync with Head Office is used) |

# 

# \## Demo logins

# 

# | Username | Password | Role | Can do |

# |---|---|---|---|

# | cashier | Cashier@2026 | CASHIER | sell |

# | supervisor | Super@2026 | SUPERVISOR | sell, view stock, sync with head office |

# | admin | Admin@2026 | ADMIN | everything above and open the back office |

# 

# Passwords are stored only as salted PBKDF2 hashes. After three failed logins the Login button is disabled for 30 seconds.

# 

# \## Features

# 

# \- `saveSale()` inserts the sale, its items and the stock reductions in one transaction and rolls everything back if any product has too little stock.

# \- The cart, the total, the Checkout button and the quantity validation are bound to `PosViewModel` (MVVM). The controllers contain no SQL.

# \- Product search and checkout run in a JavaFX `Task` with a progress indicator; database errors are shown in an `Alert`.

# \- Payments use an abstract `Payment` class: `CashPayment` computes the change and `MpesaPayment` accepts only a 10-character code. `Receipt` is immutable.

# \- The back office shows prices as KES 1,250.00 and low stock in red. The daily sales report loads in a `SwingWorker` with a progress bar.

# \- If the head-office server cannot be reached, the client shows "Head office offline" and keeps working.

# 

# \## Would an ORM suit this system better than plain JDBC?

# 

# \*(Rewrite this section in your own words before submitting.)\*

# 

# For this system I think plain JDBC is the better choice, although an ORM such as Hibernate or JPA would also work.

# 

# REASON: The database is small as it has only four tables and simple queries, so there is little repetitive mapping code for an ORM to save. The most important operation, `saveSale()`, needs exact control: one transaction, and a stock check written as a single `UPDATE ... WHERE stock >= ?` so two cashiers can never sell the last bags. In JDBC this is a few lines of visible SQL. With JPA the same safety needs locking or versioning to be configured correctly. JDBC also adds no framework, keeps the three programs small, and every query is a `PreparedStatement` that can be read and checked.

# 

# What an ORM would improve: An ORM removes the repetitive code that turns result sets into objects and back, handles relationships such as a sale and its items, and makes it easier to change the schema or switch databases.

# 

# Conclusion: For a four-table shop system, JDBC with a DAO layer is simple and sufficient. If the system grew to many tables, many complex relationships and many reports, then an ORM wouldbecome a better choice,nas it would save a lot of mapping code .

