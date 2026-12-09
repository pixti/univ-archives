# 6-1. LINUX 사용자 관리 개요

[🏠 6주차 학습 가이드](README.md) · 다음: [6-2. 사용자 · 그룹 관리 명령 ▶](6-2-user-group-commands.md)

---

## 1. LINUX 사용자 관리

- 리눅스는 **다중 사용자 시스템**(Multi-User System)이다.
- 따라서 사용자를 구별하고, 사용자에게 적절한 자원을 할당하는 방법이 필요하다.
- **사용자 계정**은 사용자가 시스템에 접근할 수 있는 유일한 방법이며, 시스템 관리자가 사용자의 접근 권한을 통제하는 수단이다.

### 사용자 계정 관련 파일

| 파일 | 내용 |
|---|---|
| `/etc/passwd` | 사용자 계정 정보가 저장된 기본 파일 |
| `/etc/shadow` | 사용자 암호를 저장하는 파일 |
| `/etc/group` | 시스템에 등록된 그룹에 대한 정보가 저장된 파일 |
| `/etc/gshadow` | 그룹 암호가 저장된 파일 (리눅스에만 있음) |
| `/etc/login.defs` | 사용자 계정의 설정과 관련된 기본값을 정의한 파일 |

---

## 2. 사용자 계정 정보 파일: `/etc/passwd`

한 줄이 한 계정이며, 7개 항목을 콜론(`:`)으로 구분한다.

![/etc/passwd의 한 줄 oss:x:1000:1000:oss,,,:/home/oss:/bin/bash와 /etc/shadow의 한 줄을 항목별로 나눈 그림](images/passwd-shadow-fields.svg)

```text
로그인ID : x : UID : GID : 설명 : 홈 디렉터리 : 로그인 셸
   ①      ②    ③     ④     ⑤        ⑥            ⑦
```

| 번호 | 항목 | 의미 |
|:-:|---|---|
| ① | 로그인 ID | 사용자 계정의 이름. 32자까지 허용한다(8자 이내 추천). |
| ② | `x` | 초기 유닉스 시스템에서는 사용자 암호를 여기에 저장했다. 현재는 `/etc/shadow`를 사용하므로 `x`로 표시한다. |
| ③ | UID | 시스템이 사용자를 구별하기 위해 사용하는 번호 |
| ④ | GID | 시스템에 등록된 그룹의 식별 번호(`/etc/group`에 지정된 번호) |
| ⑤ | 설명 | 사용자에 대한 일반적인 정보 |
| ⑥ | 홈 디렉터리 | 사용자 계정에 할당된 홈 디렉터리의 **절대 경로** |
| ⑦ | 로그인 셸 | 사용자의 로그인 셸. 우분투는 기본적으로 `/bin/bash`이다. |

- **UID 범위**
  - 0\~999, 65534번은 시스템 사용자용 UID이다(0: root, 1: daemon, 2: bin).
  - 일반 사용자는 1000번부터 할당한다.
  - 로그인 ID가 달라도 **UID가 같으면 같은 사용자**로 판단한다.

---

## 3. 사용자 암호 파일: `/etc/shadow`

```text
로그인ID : 암호 : 최종 변경일 : MIN : MAX : WARNING : INACTIVE : EXPIRE : Flag
   ①       ②         ③         ④     ⑤       ⑥         ⑦         ⑧       ⑨
```

| 번호 | 항목 | 의미 |
|:-:|---|---|
| ① | 로그인 ID | 사용자 계정의 이름 |
| ② | 암호 | 실제 비밀번호가 암호화되어 저장된다. `!`로 시작하면 암호가 잠긴 계정이다. |
| ③ | 최종 변경일 | 암호가 마지막으로 바뀐 날짜(1970-01-01부터의 일수) |
| ④ | MIN | 암호를 바꾼 뒤 사용해야 하는 최소 기간 |
| ⑤ | MAX | 암호를 사용할 수 있는 최대 기간 |
| ⑥ | WARNING | 암호가 만료되기 전에 경고를 시작하는 날수 |
| ⑦ | INACTIVE | 암호가 만료된 뒤에도 이 항목에 지정한 날수 동안은 로그인할 수 있다. |
| ⑧ | EXPIRE | 사용자 계정이 만료되는 날 |
| ⑨ | Flag | 앞으로 사용할 목적으로 비워 둔 항목 |

---

## 4. 그룹 정보 파일: `/etc/group`

```text
그룹명 : 그룹 암호 : GID : 그룹 멤버
```

| 항목 | 의미 |
|---|---|
| 그룹명 | 그룹의 이름 |
| 그룹 암호 | 그룹의 암호. 이곳이나 `/etc/gshadow` 파일에 저장할 수 있다. |
| GID | 그룹을 식별하는 번호 |
| 그룹 멤버 | 그룹에 속한 멤버들의 사용자 계정 이름을 쉼표(`,`)로 구분하여 나열한다. |

## 5. 그룹 암호 파일: `/etc/gshadow`

```text
그룹명 : 그룹 암호 : 그룹 관리자 : 그룹 멤버
```

| 항목 | 의미 |
|---|---|
| 그룹명 | 그룹의 이름 |
| 그룹 암호 | 암호화된 그룹의 암호 |
| 그룹 관리자 | 그룹의 암호나 멤버를 바꿀 수 있는 사용자 계정 (여러 개일 경우 쉼표로 구분) |
| 그룹 멤버 | 그룹에 속한 멤버들의 사용자 계정 이름을 쉼표로 구분 |

---

## 6. 사용자 계정 설정 기본값 파일: `/etc/login.defs`

| 항목 | 기본값 | 의미 |
|---|---|---|
| `MAIL_DIR` | `/var/mail` | 기본 메일 디렉터리 |
| `PASS_MAX_DAYS` | 99999 | 암호 사용을 허용하는 최대 기간 |
| `PASS_MIN_DAYS` | 0 | 암호를 바꾼 뒤 사용해야 하는 최소 기간 |
| `PASS_WARN_AGE` | 7 | 암호 사용 기간이 만료되기 전에 경고를 표시할 날수 |
| `UID_MIN`, `UID_MAX` | 1000\~60000 | 사용자 계정의 UID 범위 |
| `SYS_UID_MIN`, `SYS_UID_MAX` | 100\~999 | 시스템 계정의 UID 범위 |
| `GID_MIN`, `GID_MAX` | 1000\~60000 | 사용자 계정의 GID 범위 |
| `SYS_GID_MIN`, `SYS_GID_MAX` | 101\~999 | 시스템 계정의 GID 범위 |
| `USERGROUPS_ENAB` | yes | 사용자 계정을 삭제할 때 그룹도 삭제할지 여부 |
| `ENCRYPT_METHOD` | YESCRYPT | 암호화 알고리즘 |

---

## 7. 다른 사용자 계정으로 명령 실행

### 7.1 `sudo`: 다른 계정의 권한만 빌려 명령 실행

```text
sudo [옵션] [명령]
```

- `sudo`(substitute user do)는 현재 계정에서 **다른 계정의 권한만 빌려서** 명령을 실행한다.
- 주로 **슈퍼유저(root) 계정으로 명령을 실행**할 때 사용한다.

```text
oss@Ubuntu:~$ mkdir dir-user               ← 사용자 소유 디렉터리 생성
oss@Ubuntu:~$ sudo mkdir dir-root1         ← root 소유 디렉터리 생성
oss@Ubuntu:~$ sudo -u root mkdir dir-root2 ← -u: 권한을 빌릴 사용자 지정
oss@Ubuntu:~$ ls -l | grep dir             ← 디렉터리 속성 확인
oss@Ubuntu:~$ cat /etc/sudoers
cat: /etc/sudoers: 허가 거부
oss@Ubuntu:~$ sudo cat /etc/sudoers        ← root 권한으로 읽기
oss@Ubuntu:~$ sudo -i -u user1             ← 특정 사용자 계정으로 로그인
user1@Ubuntu:~$
```

- 💡 `/etc/sudoers`는 `sudo`를 쓸 수 있는 사용자와 권한을 정의한 파일이며, root만 읽을 수 있다.

### 7.2 `su`: 다른 사용자 계정으로 전환

```text
su [옵션] [-] [사용자계정 [인수...]]
```

- `su`(super user / substitute user / switch user)는 **로그아웃하지 않고 다른 사용자 계정으로 전환**한다. 사용자 계정을 생략하면 root로 전환한다.
- **`-` 옵션**을 쓰면 해당 사용자의 환경(홈 디렉터리, 환경 변수)으로 쉘을 실행한다.
- `exit` 명령으로 쉘을 끝내고 원래 사용자로 돌아온다.

```text
oss@Ubuntu:~$ pwd
/home/oss
oss@Ubuntu:~$ su                       ← 환경은 그대로 두고 root로 전환
root@Ubuntu:/home/oss# pwd
/home/oss                              ← 작업 디렉터리가 바뀌지 않음
root@Ubuntu:/home/oss# exit
oss@Ubuntu:~$ su -                     ← root의 환경으로 전환
root@Ubuntu:~# pwd
/root                                  ← root의 홈 디렉터리로 이동
```

- ★ `sudo`는 명령 하나만 다른 권한으로 실행하고, `su`는 쉘 자체를 다른 사용자로 바꾼다. `sudo`는 **자기 암호**를, `su`는 **전환할 사용자의 암호**를 묻는다.

---

## 연습문제

**01.** 사용자 계정과 관련된 다섯 파일 `/etc/passwd`, `/etc/shadow`, `/etc/group`, `/etc/gshadow`, `/etc/login.defs`가 각각 저장하는 내용을 쓰시오.

<details><summary>풀이</summary>

- `/etc/passwd`: 사용자 계정 정보
- `/etc/shadow`: 사용자 암호(암호화된 형태)
- `/etc/group`: 그룹 정보
- `/etc/gshadow`: 그룹 암호
- `/etc/login.defs`: 사용자 계정 설정의 기본값(UID 범위, 암호 사용 기간 등)

</details>

**02.** `/etc/passwd`의 다음 줄을 보고 물음에 답하시오.

```text
user3:x:2000:100::/home/user3:/bin/sh
```

1. 로그인 ID, UID, GID, 홈 디렉터리, 로그인 쉘을 쓰시오.
2. 두 번째 항목이 `x`인 이유를 쓰시오.
3. 이 사용자는 시스템 사용자인가, 일반 사용자인가?

<details><summary>풀이</summary>

1. 로그인 ID `user3`, UID `2000`, GID `100`, 홈 디렉터리 `/home/user3`, 로그인 쉘 `/bin/sh` (설명 항목은 비어 있다)
2. 초기 유닉스는 이 자리에 암호를 저장했지만, 지금은 암호를 `/etc/shadow`에 따로 저장하므로 `x`로 표시한다.
3. UID가 1000 이상이므로 **일반 사용자**이다(0\~999, 65534는 시스템 사용자).

</details>

**03.** 로그인 ID가 서로 다른 두 계정의 UID가 같으면 시스템은 이들을 어떻게 판단하는지 쓰시오.

<details><summary>풀이</summary>

시스템은 사용자를 이름이 아니라 **UID로 구별**하므로 **같은 사용자**로 판단한다.

</details>

**04.** `/etc/shadow`의 암호 항목이 `!`로 시작하면 무엇을 뜻하는지 쓰고, MAX · WARNING · INACTIVE 항목의 의미를 쓰시오.

<details><summary>풀이</summary>

- `!`로 시작하면 **암호가 잠긴 계정**이다.
- **MAX**: 암호를 사용할 수 있는 최대 기간
- **WARNING**: 암호가 만료되기 며칠 전부터 경고할지
- **INACTIVE**: 암호가 만료된 뒤에도 로그인을 허용하는 날수

</details>

**05.** 일반 사용자 `oss`가 다음 일을 하려고 한다. 알맞은 명령을 쓰시오.

1. root 권한으로 `/etc/sudoers` 파일의 내용을 본다.
2. 로그아웃하지 않고 root의 환경(홈 디렉터리, 환경 변수)으로 전환한다.
3. 2번에서 전환한 쉘을 끝내고 원래 사용자로 돌아온다.

<details><summary>풀이</summary>

1. `sudo cat /etc/sudoers`
2. `su -`
3. `exit`

</details>

**06.** `sudo`와 `su`의 차이를 "실행 범위"와 "묻는 암호"로 설명하시오. 또 `su`와 `su -`의 차이를 쓰시오.

<details><summary>풀이</summary>

- `sudo`는 **명령 하나만** 다른 계정(주로 root)의 권한으로 실행하고, **자기 암호**를 묻는다.
- `su`는 **쉘 자체를** 다른 사용자로 바꾸고, **전환할 사용자의 암호**를 묻는다.
- `su`는 현재 환경(작업 디렉터리 등)을 그대로 두고 전환하고, `su -`는 **전환할 사용자의 환경**(홈 디렉터리, 환경 변수)으로 쉘을 실행한다.

</details>

---

[🏠 6주차 학습 가이드](README.md) · 다음: [6-2. 사용자 · 그룹 관리 명령 ▶](6-2-user-group-commands.md)
