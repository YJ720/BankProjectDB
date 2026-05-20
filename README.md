# URECA Bank · 계좌 관리 시스템

Java Swing + JDBC 기반의 **은행 계좌 관리 데스크톱 애플리케이션**입니다.  
MVC 패턴으로 구성되어 있으며, 계좌 CRUD·이체·조회 기능을 GUI로 제공합니다.

> 계좌 등록·수정·삭제·이체는 **MySQL에 즉시 반영**됩니다.  
> 이체 시 출금·입금·거래 이력은 **JDBC 트랜잭션**으로 묶여, 중간 오류 시 전체가 롤백됩니다.

---

## 주요 기능

| 영역 | 기능 |
|------|------|
| 계좌 정보 관리 | 등록, 수정, 삭제, 계좌번호로 조회 (계좌·은행·고객·연락처·잔액) |
| 계좌 이체 | 출금/입금 계좌번호·은행명·금액 입력 후 이체 |
| 전체 계좌 목록 | JTable로 전체 계좌 표시, 행 클릭 시 폼 자동 입력 |
| 이체 내역 | DB `TRANSACTION_HISTORY` 전체 조회 |

- 입력값 검증 (빈 값, 숫자 형식, 은행명 일치 등)
- 성공/실패 메시지 (`JOptionPane`)
- `JSplitPane` 좌우 분할 UI

---

## 기술 스택

- **Language:** Java
- **UI:** Java Swing
- **DB:** MySQL
- **DB 연동:** JDBC (`mysql-connector-java-8.0.13.jar`)
- **IDE:** Eclipse (Dynamic Web / Java Project)

---

## 프로젝트 구조

```
BankProjectDB/
├── src/com/bank/
│   ├── Main.java                 # 애플리케이션 진입점
│   ├── util/
│   │   └── DBUtil.java           # JDBC 연결 (싱글톤)
│   ├── model/
│   │   ├── dto/                  # 데이터 객체 (Account, Member, Bank, …)
│   │   ├── dao/                  # DB 접근 (JDBC SQL)
│   │   └── service/              # 비즈니스 로직 (트랜잭션 처리)
│   └── view/                     # Swing UI + Controller
│       ├── BankUI.java
│       ├── BankUIController.java
│       ├── AccountFormPanel.java
│       ├── TransferPanel.java
│       ├── AccountTablePanel.java
│       ├── TransactionHistoryPanel.java
│       └── UITheme.java
├── res/
│   └── mysql-connector-java-8.0.13.jar
├── docs/
│   └── 요청서.md
└── README.md
```

### 계층별 역할

```
[View / Controller]  →  BankService  →  DAO  →  MySQL
```

| 계층 | 설명 |
|------|------|
| **DTO** | 테이블 데이터를 담는 객체 (`Account`, `Member`, `Bank`, `Transaction`) |
| **DAO** | SQL 실행 (조회·등록·수정·삭제·이체) |
| **Service** | 업무 규칙 처리 (잔액 검사, 중복 계좌 검사, 이체 등) |
| **Store** | 실행 중 변경 사항을 보관하는 인메모리 저장소 |

---

## 사전 요구 사항

1. **JDK 8 이상**
2. **MySQL** 서버 실행 중
3. **bankdb** 데이터베이스 및 테이블 준비

### DB 테이블 (예시)

| 테이블 | 주요 컬럼 |
|--------|-----------|
| `ACCOUNT` | accid, memid, bank_code, balance |
| `MEMBER` | custid, name, phone |
| `BANK` | bank_code, bank_name |
| `TRANSACTION_HISTORY` | txid, fromacc, toacc, amount, txdate |

### DB 연결 설정

`src/com/bank/util/DBUtil.java`에서 접속 정보를 환경에 맞게 수정합니다.

```java
// 기본값
URL  : jdbc:mysql://localhost:3306/bankdb?...
ID   : ureca
PW   : ureca
```

---

## 실행 방법

### Eclipse

1. **File → Import → Existing Projects into Workspace**
2. 프로젝트 루트 선택 후 Import
3. `res/mysql-connector-java-8.0.13.jar`가 Build Path에 포함되어 있는지 확인
4. `com.bank.Main` 실행 (Run As → Java Application)

### 명령줄

```bash
# 컴파일
javac -encoding UTF-8 -d bin -cp res/mysql-connector-java-8.0.13.jar src/com/bank/**/*.java

# 실행 (Windows)
java -cp "bin;res/mysql-connector-java-8.0.13.jar" com.bank.Main

# 실행 (macOS / Linux)
java -cp "bin:res/mysql-connector-java-8.0.13.jar" com.bank.Main
```

> PowerShell에서 한 번에 컴파일할 때:
> ```powershell
> javac -encoding UTF-8 -d bin -cp res\mysql-connector-java-8.0.13.jar `
>   (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
> ```

---

## 화면 구성

`JSplitPane`으로 좌·우 분할:

```
+--------------------------------------------------------------+
|                        URECA Bank                            |
+-----------------------------+--------------------------------+
|  Account management (tab)   |  All accounts (tab)            |
|  Transfer (tab)             |  Transaction history (tab)     |
|                             |                                |
|  Form + buttons             |  JTable + Refresh              |
+-----------------------------+--------------------------------+
```

| 위치 | 탭 | 내용 |
|------|-----|------|
| 좌측 | 계좌 정보 관리 | 계좌 등록·수정·삭제·조회 폼 |
| 좌측 | 계좌 이체 | 출금/입금 계좌·금액 입력 |
| 우측 | 전체 계좌 목록 | 계좌 JTable, 행 클릭 시 폼 연동 |
| 우측 | 이체 내역 | `TRANSACTION_HISTORY` 조회 |

---

## 예외 처리

| 예외 | 발생 상황 |
|------|-----------|
| `AccountNotFoundException` | 존재하지 않는 계좌 조회·이체·삭제 |
| `InsufficientBalanceException` | 이체 금액이 잔액보다 클 때 |
| `SQLException` | DB 연결 실패 등 |
| `IllegalArgumentException` | UI 입력값 검증 실패 |

---

## 참고

- 상세 요구사항: [`docs/요청서.md`](docs/요청서.md)
- 이체·계좌 변경은 DB에 영구 저장됩니다.
- 이체 실패 시 `rollback`으로 출금·입금·거래 이력이 함께 취소됩니다.

---

## License

이 프로젝트는 교육·테스트 목적으로 사용됩니다. 필요 시 라이선스를 추가하세요.
