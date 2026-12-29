# 4-3. 파일 속성 명령

[🏠 4주차 학습 가이드](README.md) · [◀ 4-2. 파일 관련 명령](4-2-file-commands.md) · 다음: [4-4. 프로세스 관리 명령 ▶](4-4-process-commands.md)

---

## 1. 파일 종류 확인: `file`, 소속 그룹 확인: `groups`

| 명령 | 의미 |
|---|---|
| `file 파일` | 파일의 종류(텍스트, 실행 파일, 장치 파일 등)를 확인한다. |
| `groups [사용자명]` | 사용자가 속한 그룹을 확인한다. 사용자명을 생략하면 현재 사용자의 그룹을 출력한다. |

```text
oss@Ubuntu:~$ file /etc/hosts
oss@Ubuntu:~$ file /dev/tty0 /dev/stdin /etc/passwd
oss@Ubuntu:~$ groups
oss@Ubuntu:~$ groups root
oss@Ubuntu:~$ groups oss          ← 본인의 계정을 입력해서 확인
```

---

## 2. 파일의 접근 권한 표기 방식

```text
oss@Ubuntu:~$ ls -l dir1
-rw-r--r-- 2 oss oss 221 12월 31  2026 text1
```

- 접근 권한 9자리는 **소유자(owner, user) · 그룹(group) · 기타 사용자(others)** 순서로 3자리씩 나뉜다.
- 각 자리는 **읽기(r) · 쓰기(w) · 실행(x)** 권한이며, 권한이 없으면 `-`로 표시한다.

![접근 권한 rw-r--r--를 소유자 · 그룹 · 기타로 나누어 r=4, w=2, x=1을 더하면 644](images/permission-bits.svg)


### 기호 모드와 숫자 모드

| | 소유자 | 그룹 | 기타 사용자 |
|---|:-:|:-:|:-:|
| **기호 모드** | `rw-` | `r--` | `r--` |
| 2진수 | 110 | 100 | 100 |
| **숫자 모드** | **6** | **4** | **4** |

- 숫자 모드는 각 권한을 **r = 4, w = 2, x = 1**로 보고 더한 8진수이다. 위의 `rw-r--r--`는 **644**이다.

| 접근 권한 | 숫자 | 의미 |
|---|:-:|---|
| `rwxr-xr-x` | 755 | 소유자는 읽기 · 쓰기 · 실행, 그룹과 기타 사용자는 읽기 · 실행 권한 |
| `r-xr-xr-x` | 555 | 소유자, 그룹, 기타 사용자 모두 읽기 · 실행 권한 |
| `rw-------` | 600 | 소유자만 읽기 · 쓰기 권한을 가지고, 그룹과 기타 사용자는 아무 권한 없음 |
| `rw-rw-rw-` | 666 | 소유자, 그룹, 기타 사용자 모두 읽기 · 쓰기 권한 |
| `rwxrwxrwx` | 777 | 소유자, 그룹, 기타 사용자 모두 읽기 · 쓰기 · 실행 권한 |
| `r--------` | 400 | 소유자만 읽기 권한을 가짐 |

---

## 3. 파일 접근 권한 변경: `chmod`

```text
chmod [옵션] 설정권한 대상파일(디렉터리)
```

### 기호를 이용한 권한 설정

```text
대상(u, g, o, a)  연산자(+, -, =)  권한(r, w, x)
```

| 기호 | 의미 |
|---|---|
| `u` / `g` / `o` / `a` | 소유자(user) / 그룹(group) / 기타 사용자(others) / 모두(all) |
| `+` / `-` / `=` | 권한 추가 / 권한 제거 / 권한을 지정한 값으로 설정 |

```text
oss@Ubuntu:~$ ls -l dir1
-rw-r--r-- 2 oss oss 221 12월 31  2026 text1
oss@Ubuntu:~$ chmod u-w dir1/text1          ← 소유자의 쓰기 권한 제거
-r--r--r-- 2 oss oss 221 12월 31  2026 text1
oss@Ubuntu:~$ chmod ugo+rwx dir1/text1      ← 모두에게 rwx 추가 (a+rwx, a=rwx와 같음)
```

### 숫자를 이용한 권한 설정

```text
oss@Ubuntu:~$ chmod 111 dir1/text1
---x--x--x 2 oss oss 221 12월 31  2026 text1
oss@Ubuntu:~$ chmod 222 dir1/text1
--w--w--w- 2 oss oss 221 12월 31  2026 text1
oss@Ubuntu:~$ chmod 444 dir1/text1
-r--r--r-- 2 oss oss 221 12월 31  2026 text1
oss@Ubuntu:~$ chmod 777 dir1/text1
-rwxrwxrwx 2 oss oss 221 12월 31  2026 text1
```

- 운영체제 [14-2 유닉스 chmod](../../../computer-engineering/operating-systems/week14-file-system/14-2-partition-file-structure.md#3-유닉스-chmod)에서도 같은 권한 표기와 숫자 모드를 다룬다. 권한 정보는 파일의 inode에 저장된다([4-1](4-1-linux-files.md#5-linux-파일-시스템의-파일-구조)).
- 이 권한은 10주차에 쉘 스크립트를 실행할 때 다시 쓴다. 스크립트를 `./name.sh`로 실행하려면 `chmod 711`이나 `755`로 실행 권한(x)을 줘야 한다([10-1](../week10-shell-scripting/10-1-shell-script-basics.md#2-쉘-스크립트-파일-생성-절차)).

---

## 4. 기본 접근 권한 확인 및 변경: `umask`

```text
umask [옵션] [마스크값]
```

- 파일이나 디렉터리를 **새로 만들 때** 적용되는 기본 접근 권한을 정한다.
- 마스크값은 **부여하지 않을 권한**을 나타낸다. 새 파일의 권한은 기본값(파일 666, 디렉터리 777)에서 마스크값에 해당하는 권한을 뺀 것이다.

| 명령 | 결과 |
|---|---|
| `umask` | 현재 마스크값 출력. `0002`는 `--------w-`, 즉 **기타 사용자에게 쓰기 권한을 부여하지 않겠다**는 뜻이다. |
| `umask -S` | 마스크를 적용했을 때 부여되는 권한을 기호로 출력한다. `u=rwx,g=rwx,o=rx` |
| `umask 077` | 마스크값을 `077`로 바꾼다. 소유자는 rwx, **그룹과 기타 사용자에게는 아무 권한도 부여하지 않겠다**는 뜻이다. |

```text
oss@Ubuntu:~$ umask 077
oss@Ubuntu:~$ touch masktest.txt
oss@Ubuntu:~$ ls -l masktest.txt
-rw-------  1 oss  oss  0  9월 20 16:39 masktest.txt     ← 666에서 077을 빼서 600
```

- 💡 **참고**: 일반 파일은 실행 권한 없이 만들어지므로 기본값이 666이다. 그래서 `umask 077`일 때 새 파일은 `rw-------`(600), 새 디렉터리는 `rwx------`(700)가 된다.

![umask 077일 때 일반 파일은 666에서 600, 디렉터리는 777에서 700이 된다](images/umask-calc.svg)

---

## 5. 소유자 변경: `chown`, 소유 그룹 변경: `chgrp`

파일의 소유자와 그룹을 바꾸는 명령은 사용자 관리와 함께 [6주차 6-2](../week06-user-filesystem-commands/6-2-user-group-commands.md#4-소유자소유-그룹-변경-chown-chgrp)에서 다룬다.

---

## 연습문제

**01.** 다음 접근 권한을 숫자 모드로 바꾸시오.

1. `rwxr-x---`
2. `rw-r-----`
3. `r-x------`
4. `rwx--x--x`

<details><summary>풀이</summary>

r = 4, w = 2, x = 1을 소유자 · 그룹 · 기타 사용자별로 더한다.

1. 7 · 5 · 0 → **750**
2. 6 · 4 · 0 → **640**
3. 5 · 0 · 0 → **500**
4. 7 · 1 · 1 → **711**

</details>

**02.** 다음 숫자 모드를 기호 모드로 바꾸고 의미를 쓰시오.

1. `755`
2. `600`

<details><summary>풀이</summary>

1. `rwxr-xr-x`: 소유자는 읽기 · 쓰기 · 실행, 그룹과 기타 사용자는 읽기 · 실행
2. `rw-------`: 소유자만 읽기 · 쓰기, 나머지는 권한 없음

</details>

**03.** `report.txt`의 현재 권한이 `rw-r--r--`이다. 다음 명령을 **차례로** 실행한 뒤의 권한을 각각 쓰시오.

```bash
$ chmod g+w report.txt
$ chmod o-r report.txt
$ chmod u+x,g-w report.txt
$ chmod a=r report.txt
```

<details><summary>풀이</summary>

1. `rw-rw-r--` (그룹에 쓰기 추가)
2. `rw-rw----` (기타 사용자의 읽기 제거)
3. `rwxr-----` (소유자에 실행 추가, 그룹의 쓰기 제거)
4. `r--r--r--` (모두 읽기만으로 설정)

</details>

**04.** 다음 상황에 알맞은 명령을 쓰시오.

1. 쉘 스크립트 `hello.sh`를 `./hello.sh`로 실행하려는데 `Permission denied`가 난다. 소유자는 모든 권한을, 나머지는 읽기 · 실행 권한을 갖도록 바꾼다(숫자 모드).
2. 비밀번호를 적어 둔 `secret.txt`를 나만 읽고 쓸 수 있게 한다(숫자 모드).
3. 모든 사용자에게서 `data.txt`의 쓰기 권한을 없앤다(기호 모드).

<details><summary>풀이</summary>

1. `chmod 755 hello.sh`
2. `chmod 600 secret.txt`
3. `chmod a-w data.txt`

</details>

**05.** umask 값이 `022`일 때 새로 만든 일반 파일과 디렉터리의 권한을 숫자와 기호로 쓰시오.

<details><summary>풀이</summary>

마스크값은 **주지 않을 권한**이다. 기본값에서 그룹 · 기타의 쓰기(w)를 뺀다.

- 일반 파일: 666 → **644** (`rw-r--r--`)
- 디렉터리: 777 → **755** (`rwxr-xr-x`)

</details>

**06.** 앞으로 만드는 파일과 디렉터리를 그룹과 기타 사용자가 전혀 접근할 수 없게 하려고 한다. 설정할 umask 명령을 쓰고, 그 뒤 `touch a.txt`와 `mkdir d`로 만든 항목의 권한을 쓰시오.

<details><summary>풀이</summary>

- `umask 077`
- `a.txt`: `rw-------`(600), `d`: `rwx------`(700)

</details>

**07.** 다음 일을 하는 명령을 쓰시오.

1. `/dev/tty0`가 어떤 종류의 파일인지 확인한다.
2. 사용자 `oss`가 속한 그룹을 확인한다.
3. 현재 umask를 기호(`u=…,g=…,o=…`)로 확인한다.

<details><summary>풀이</summary>

1. `file /dev/tty0`
2. `groups oss`
3. `umask -S`

</details>

---

[🏠 4주차 학습 가이드](README.md) · [◀ 4-2. 파일 관련 명령](4-2-file-commands.md) · 다음: [4-4. 프로세스 관리 명령 ▶](4-4-process-commands.md)
