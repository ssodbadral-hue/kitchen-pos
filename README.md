# Kitchen POS System

Java Swing kitchen point-of-sale system. Client-server architecture over TCP sockets with MySQL.  
Modelled after the NMIT Library System — same pattern, new domain.

## Requirements

- **JDK 17 or later**
- **MySQL 8** (or MariaDB 10.6+) on port 3306
- **MySQL Connector/J** JAR in the `lib/` folder  
  → Download: https://dev.mysql.com/downloads/connector/j/  
  → Place `mysql-connector-j-x.x.x.jar` inside `lib/`
- NetBeans 18+ (optional, for IDE usage)

## Database Setup

```
mysql -u root -p < db/schema.sql
```

This creates the `kitchen_pos` database, all tables, seed data, and a dedicated `pos_user` app account.

**Default logins:**

| Role  | Username | Password |
|-------|----------|----------|
| Admin | admin    | 123      |
| Staff | staff1   | 123      |
| User  | john     | 123      |
| User  | jane     | 123      |

## Configuration

**Server** (`server.properties`):
```
server.port=9092
db.host=localhost
db.port=3306
db.name=kitchen_pos
db.user=pos_user
db.password=pos1234
```

**Client** (`client.properties`):
```
server.host=192.168.1.X   # LAN IP of the server machine
server.port=9092
```

## Running

### With scripts (Windows)
```
run-server.bat        ← in one terminal
run-client.bat        ← in another terminal (repeat per device)
```

### With scripts (Linux / macOS)
```bash
chmod +x run-server.sh run-client.sh
./run-server.sh
./run-client.sh
```

### With NetBeans
1. File → Open Project → open `pos-server` folder
2. File → Open Project → open `pos-client` folder
3. Right-click `pos-server` → Run
4. Right-click `pos-client` → Run

## Roles & Features

| Role  | What they can do |
|-------|-----------------|
| **User/Customer** | Browse menu by category, add items to cart, place orders, cancel pending orders, deposit balance, view order history |
| **Staff** | See live order queue in kanban columns (Pending → Confirmed → Ready), confirm orders, mark ready, complete after serving |
| **Admin** | Everything Staff can see, plus: manage menu items & categories (add/edit/delete/toggle availability), view all orders with status filter, manage staff accounts, view all registered customers |

## Architecture

```
kitchen-pos/
├── db/
│   └── schema.sql              ← Database creation + seed data
├── pos-server/src/pos/server/
│   ├── PosServer.java          ← TCP server, one thread per client
│   ├── ClientHandler.java      ← Command dispatcher
│   ├── db/Database.java        ← JDBC connection
│   └── handler/
│       ├── AuthHandler.java
│       ├── UserHandler.java
│       ├── MenuHandler.java
│       ├── OrderHandler.java
│       ├── StaffHandler.java
│       └── AdminHandler.java
├── pos-client/src/pos/client/
│   ├── PosClient.java          ← Client entry point
│   ├── net/ServerConnection.java
│   └── ui/
│       ├── shared/             ← LoginFrame, RegisterDialog, Theme
│       ├── user/               ← UserFrame, OrderPanel, MyOrdersPanel, DepositPanel
│       ├── staff/              ← StaffFrame, OrderQueuePanel (kanban + auto-refresh)
│       └── admin/              ← AdminFrame, MenuManagementPanel, OrderHistoryPanel,
│                                  StaffManagementPanel, UserListPanel
├── lib/                        ← Place mysql-connector-j.jar here
├── server.properties
├── client.properties
├── run-server.bat / run-server.sh
└── run-client.bat  / run-client.sh
```

## Real-time

The Staff view auto-refreshes every **5 seconds** using a background `ScheduledExecutorService`.  
All mutations (place order, confirm, etc.) immediately trigger a manual refresh too.

## Protocol

Simple pipe-delimited text over TCP (same pattern as the Library system):
- Request:  `COMMAND|arg1|arg2|...`
- Response: `OK|data` or `ERR|message`
- Multi-record data: records separated by `|`, fields within a record separated by `~`
