# URECA Bank · 계좌 관리 시스템

Java Swing + JDBC 기반의 **은행 계좌 관리 데스크톱 애플리케이션**입니다.  
MVC 패턴으로 구성되어 있으며, 사용자는 계좌를 등록, 수정, 삭제, 조회 할 수 있고 계좌 간 이체를 수행하여 거래 내역에서 이체 한 수행결과를 확인 할 수 있습니다. 

> 이체 시 출금·입금·거래 이력은 **JDBC 트랜잭션**으로 묶여, 중간 오류 시 전체가 롤백됩니다.

---

## 개발 목적
1. DB 연동 실습

    JDBC, 트랜잭션(commit, rollback)학습 및 DDL, DML 학습

2. 바이브 코딩을 통한 GUI 구현

    sql문과 Dao, Dto등의 Backend적인 부분을 작성 후
    AI를 통해 Java Swing을 이용한 GUI를 구현하여 연동하는 과정을 실습

---

## 주요 기능

| 영역 | 기능 |
|------|------|
| 계좌 정보 관리 | 등록, 수정, 삭제, 계좌번호로 조회 (계좌·은행·고객·연락처·잔액) |
| 계좌 이체 | 출금/입금 계좌번호·은행명·금액 입력 후 이체 (은행명 앞 2글자 이상·`LIKE` 접두사 검증) |
| 전체 계좌 목록 | JTable로 전체 계좌 표시, 행 클릭 시 폼 자동 입력 |
| 이체 내역 | `TRANSACTION_HISTORY` 전체 조회 (최신순) |
| 은행별 현황 | 은행별 계좌 수·잔액 합계 (`GROUP BY` 집계) |

- 입력값 검증 (빈 값, 숫자 형식, 은행명 규칙 등)
- 성공/실패 메시지 (`JOptionPane`)
- `JSplitPane` 좌우 분할 UI

---

### 계층별 역할

```
[View / Controller]  →  BankService  →  DAO  →  MySQL
```

| 계층 | 설명 |
|------|------|
| **DTO** | 테이블 데이터를 담는 객체 (`Account`, `Member`, `Bank`, `Transaction`) |
| **DAO** | SQL 실행 (조회·등록·수정·삭제·이체) |
| **Service** | 업무 규칙 처리 (잔액 검사, 중복 계좌 검사, 이체 등) |

---

### DB 테이블

| 테이블 | 주요 컬럼 |
|--------|-----------|
| `ACCOUNT` | accid, memid, bank_code, balance |
| `MEMBER` | custid, name, phone |
| `BANK` | bank_code, bank_name |
| `TRANSACTION_HISTORY` | txid, fromacc, toacc, amount, txdate |

<img width="578" height="383" alt="ERD" src="https://github.com/user-attachments/assets/55096692-208c-4211-8946-bb437548e12c" />

---

## 화면 구성

`JSplitPane`으로 좌·우 분할:

| 위치 | 탭 | 내용 |
|------|-----|------|
| 좌측 | 계좌 정보 관리 | 계좌 등록·수정·삭제·조회 폼 |
| 좌측 | 계좌 이체 | 출금/입금 계좌·은행명·금액 입력 |
| 우측 | 전체 계좌 목록 | 계좌 JTable, 행 클릭 시 폼 연동 |
| 우측 | 이체 내역 | 거래 내역 JTable |
| 우측 | 은행별 현황 | 은행별 계좌 수·잔액 합계 JTable |

<img width="495" height="281" alt="2" src="https://github.com/user-attachments/assets/3d55e193-223e-49cf-a2b1-062d19ebcf42" />
<img width="495" height="281" alt="1" src="https://github.com/user-attachments/assets/7dcaaece-7852-4c8b-a24a-df4f239e21b1" />
<img width="495" height="281" alt="3" src="https://github.com/user-attachments/assets/baeff40b-853a-4f03-a522-231c52a1980a" />

---

## 예외 처리

| 예외 | 발생 상황 |
|------|-----------|
| `AccountNotFoundException` | 존재하지 않는 계좌 조회·이체·삭제 |
| `InsufficientBalanceException` | 이체 금액이 잔액보다 클 때 |
| `SQLException` | DB 연결 실패 등 |
| `IllegalArgumentException` | UI 입력값 검증 실패 |

<img width="388" height="151" alt="captrue12" src="https://github.com/user-attachments/assets/ae3b9b68-c37c-48f2-9910-4009781549f6" />
<img width="398" height="151" alt="captrue13" src="https://github.com/user-attachments/assets/67295594-f6e0-43ac-947e-716a354e2dc1" />
<img width="364" height="151" alt="captrue11" src="https://github.com/user-attachments/assets/c3fc2e68-df64-4777-97fc-e9ee0165f22f" />
<img width="511" height="151" alt="captrue10" src="https://github.com/user-attachments/assets/3d498cd7-fffe-4ae7-b63f-e8ef928b3f3f" />
<img width="329" height="151" alt="captrue5" src="https://github.com/user-attachments/assets/ce03ed2f-3758-49e3-82ce-e1376aa05a12" />
