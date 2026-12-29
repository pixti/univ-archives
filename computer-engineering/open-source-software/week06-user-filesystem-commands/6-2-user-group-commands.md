# 6-2. 사용자 · 그룹 관리 명령

[🏠 6주차 학습 가이드](README.md) · [◀ 6-1. 사용자 관리 개요](6-1-user-management.md) · 다음: [6-3. 파일 시스템 ▶](6-3-filesystem.md)

---

## 명령 한눈에 보기

| 하는 일 | 명령 |
|---|---|
| 사용자 계정 생성 | `useradd [옵션] 로그인ID`, `adduser [옵션] 로그인ID` |
| 계정 생성 기본값 확인 | `useradd -D` |
| 사용자 계정 정보 수정 | `usermod [옵션] 로그인ID` |
| 비밀번호 변경 · 삭제 | `passwd [옵션] [로그인ID]` |
| 비밀번호 유효 기간 설정 | `chage [옵션] 로그인ID` |
| 사용자 계정 삭제 | `userdel [옵션] 로그인ID` |
| 그룹 생성 | `groupadd [옵션] 그룹명`, `addgroup [옵션] 그룹명` |
| 그룹 정보 수정 · 삭제 | `groupmod [옵션] 그룹명`, `groupdel 그룹명` |
| 그룹 멤버 추가 · 삭제, 그룹 암호 | `gpasswd [옵션] 그룹명` |
| 소속 그룹 변경 | `newgrp 그룹명` |
| 로그인 사용자 확인 | `who [옵션]`, `w [사용자명]` |
| 로그인 · 로그아웃 기록 | `last` |
| UID · EUID 확인 | `whoami`, `id` |
| 소속 그룹 확인 | `groups [사용자계정]` |
| 파일 소유자 · 소유 그룹 변경 | `chown`, `chgrp` |

---

## 1. 사용자 계정 관리 명령

### 1.1 계정 생성: `useradd`

```text
useradd [옵션] [로그인ID]
```

| 명령 | 의미 |
|---|---|
| `useradd user1` | 일반 사용자는 권한이 없어 실패한다. |
| `sudo useradd user1` | root 권한으로 계정을 만든다. |
| `sudo useradd -m -d /home/user2 user2` | `-m`: 홈 디렉터리를 만든다, `-d`: 홈 디렉터리 위치를 지정한다. |
| `sudo useradd -m -d /home/user3 -u 2000 -g 100 -s /bin/sh user3` | 홈 디렉터리, UID(`-u`), GID(`-g`), 기본 쉘(`-s`)을 지정한다. |
| `tail /etc/passwd`, `ls /home` | 생성 결과를 확인한다. |

### 1.2 계정 생성 기본값 확인: `useradd -D`

```text
oss@Ubuntu:~$ useradd -D
GROUP=100                 ← users 그룹
GROUPS=
HOME=/home
INACTIVE=-1
EXPIRE=
SHELL=/bin/sh
SKEL=/etc/skel            ← 홈 디렉터리에 복사할 기본 환경 파일의 위치
CREATE_MAIL_SPOOL=no      ← 메일 디렉터리의 생성 여부
LOG_INIT=yes              ← 사용자 생성 시 기록 정보 초기화
```

- 기본 설정값은 `/etc/default/useradd` 파일에 저장되어 있다. 기본값을 바꾸려면 이 파일을 수정한다.
- `INACTIVE`가 `-1`이면 계정 잠금을 사용하지 않고, `0`이면 암호가 만료되면서 계정이 잠긴다.
- 홈 디렉터리에 복사할 기본 환경 파일은 `ls -a /etc/skel`로 확인한다.

### 1.3 계정 생성: `adduser`

```text
adduser [옵션] 로그인ID
```

| 명령 | 의미 |
|---|---|
| `sudo adduser user4` | 홈 디렉터리 생성, 암호 설정, 사용자 정보 입력까지 **대화형으로** 진행한다. |
| `sudo adduser --uid 2001 user5` | UID를 지정한다. |
| `sudo adduser --home /home/user6 --uid 2002 --gid 2001 --shell /bin/sh user6` | 홈 디렉터리, UID, GID, 쉘을 지정한다. |

- 💡 **참고**: `useradd`는 옵션으로 지정한 것만 처리하는 저수준 명령이고, `adduser`는 홈 디렉터리 생성과 암호 설정까지 묻는 대화형 명령이다.

### 1.4 계정 정보 수정: `usermod`

| 명령 | 의미 |
|---|---|
| `sudo usermod -u 1111 user1` | UID를 바꾼다. (`grep user1 /etc/passwd`로 확인) |
| `sudo usermod -l user111 user1` | 로그인 계정 이름을 `user1`에서 `user111`로 바꾼다. |
| `sudo usermod -d /home/user111 user111` | 홈 디렉터리를 바꾼다. |

### 1.5 비밀번호 변경: `passwd`

| 명령 | 의미 |
|---|---|
| `passwd` | 현재 사용자의 비밀번호를 바꾼다. |
| `sudo passwd user2` | 지정한 사용자의 비밀번호를 바꾼다. |
| `sudo passwd -d user2` | 지정한 사용자의 비밀번호를 삭제한다. |
| `sudo passwd` | 우분투 root의 초기 비밀번호를 설정한다. |
| `sudo tail /etc/shadow` | 변경 결과를 확인한다. |

### 1.6 비밀번호 유효 기간 설정: `chage`

```text
oss@Ubuntu:~$ sudo chage -l user2          ← 설정 상태 확인
마지막으로 암호를 바꾼 날        : 10월 10, 2026
암호 만료                        : 안함
암호가 비활성화 기간             : 안함
계정 만료                        : 안함
암호를 바꿀 수 있는 최소 날 수   : 0
암호를 바꿔야 하는 최대 날 수    : 99999
암호 만료 예고를 하는 날 수      : 7
oss@Ubuntu:~$ sudo chage -m 2 -M 100 -W 5 -I 10 -E 2026-12-31 user2
```

| 옵션 | 의미 |
|---|---|
| `-l` | 설정 상태를 출력한다. |
| `-m` | 최소 사용 기간(min) |
| `-M` | 최대 사용 기간(Max) |
| `-W` | 만료 전 경고 날수(Warning) |
| `-I` | 만료 후 비활성화까지의 날수(Inactive) |
| `-E` | 계정 만료일(Expire) |

### 1.7 계정 삭제: `userdel`

| 명령 | 의미 |
|---|---|
| `sudo userdel user2` | 계정을 삭제한다. 홈 디렉터리는 남는다. |
| `sudo userdel -r user3` | `-r`: 홈 디렉터리도 함께 삭제한다. |

- 계정을 삭제했다면, 홈 디렉터리가 아닌 곳에 있는 그 계정 소유의 파일도 찾아서 모두 삭제하는 것이 바람직하다.
  ```bash
  $ sudo find / -user 1002 -exec rm -r {} \; &
  ```

---

## 2. 그룹 관리 명령

### 2.1 그룹 생성: `groupadd`, `addgroup`

| 명령 | 의미 |
|---|---|
| `sudo groupadd testgrp1` | 그룹을 만든다. |
| `sudo groupadd -g 3000 testgrp2` | GID를 지정하여 그룹을 만든다. |
| `sudo addgroup testgrp3` | 그룹을 만든다. |
| `sudo addgroup --gid 4000 testgrp4` | GID를 지정하여 그룹을 만든다. |
| `grep test /etc/group` | 생성 결과를 확인한다. |

### 2.2 그룹 수정과 삭제: `groupmod`, `groupdel`

| 명령 | 의미 |
|---|---|
| `sudo groupmod -g 3001 testgrp2` | GID를 바꾼다. |
| `sudo groupmod -g 3001 -o testgrp4` | `-o`: 다른 그룹과 GID가 **중복되는 것을 허용**한다. |
| `sudo groupmod -n testgrp44 testgrp4` | `-n`: 그룹 이름을 바꾼다. |
| `sudo groupdel testgrp3` | 그룹을 삭제한다. |

### 2.3 그룹 멤버와 암호: `gpasswd`

- `/etc/group`, `/etc/gshadow` 파일을 관리한다.

| 명령 | 의미 |
|---|---|
| `grep testgrp1 /etc/group` | 그룹 멤버를 확인한다. |
| `sudo gpasswd -a user4 testgrp1` | `-a`: 그룹에 멤버를 추가한다. |
| `sudo gpasswd -d user4 testgrp1` | `-d`: 그룹에서 멤버를 삭제한다. |
| `sudo gpasswd testgrp1` | 그룹 암호를 설정한다. |
| `sudo gpasswd -r testgrp1` | `-r`: 그룹 암호를 제거한다. |
| `sudo grep testgrp1 /etc/gshadow` | 결과를 확인한다. |

### 2.4 소속 그룹 변경: `newgrp`

```text
oss@Ubuntu:~$ su - user4
user4@Ubuntu:~$ id                        ← 현재 로그인한 사용자의 소속 그룹 확인
uid=1003(user4) gid=1003(user4) groups=1003(user4),100(users)
user4@Ubuntu:~$ newgrp testgrp1           ← 기본 그룹을 testgrp1로 변경
user4@Ubuntu:~$ id
uid=1003(user4) gid=2002(testgrp1) groups=2002(testgrp1),100(users),1003(user4)
```

- `newgrp`는 현재 사용자의 **기본 그룹(gid)** 을 바꾼 새 쉘을 연다. 이후 만드는 파일은 바뀐 그룹 소유가 된다.

---

## 3. 사용자 정보 관리 명령

### 3.1 로그인 정보: `who`, `w`, `last`

| 명령 | 의미 |
|---|---|
| `who` | 현재 로그인한 사용자 정보를 출력한다. |
| `who -H` | 각 항목의 제목까지 출력한다. |
| `who -q` | 로그인한 사용자 수와 계정 이름을 출력한다. |
| `who -b` | 마지막 부팅 날짜와 시간을 출력한다. |
| `w [사용자명]` | 시스템 사용자 정보와 **작업 정보**(무엇을 실행 중인지)를 출력한다. |
| `last` | 시스템의 로그인 · 로그아웃 기록을 출력한다. |

### 3.2 UID와 EUID: `whoami`, `id`

- **UID**: 사용자가 로그인할 때 사용한 계정의 UID
- **EUID**(Effective UID): 현재 명령을 수행하는 주체의 UID
- 사용자가 로그인하면 UID = EUID이고, 다른 사용자로 전환하면(`su user2`) **UID ≠ EUID**이다.

```text
로그인: user1   →   UID 1000, EUID 1000
su user2        →   UID 1000, EUID 1001
```

| 명령 | 의미 |
|---|---|
| `whoami` | 현재 명령을 수행하는 사용자(EUID)의 이름을 출력한다. |
| `id` | UID, GID, 소속 그룹을 모두 출력한다. |
| `id -u` / `id -n -u` | EUID / EUID 이름 |
| `id -g` / `id -n -g` | EGID / EGID 이름 |
| `id -G` / `id -n -G` | 소속 GID 모두 / 소속 그룹 이름 모두 |

### 3.3 소속 그룹 확인: `groups`

```text
oss@Ubuntu:~$ groups
oss adm cdrom sudo dip plugdev lpadmin lxd sambashare vboxsf
oss@Ubuntu:~$ groups user4
user4 testgrp1
```

---

## 4. 소유자·소유 그룹 변경: `chown`, `chgrp`

- 4주차 [4-3](../week04-file-process-commands/4-3-file-attribute-commands.md#5-소유자-변경-chown-소유-그룹-변경-chgrp)에서 처음 배운 명령이다. 소유자 · 그룹은 [4-3 권한 표기](../week04-file-process-commands/4-3-file-attribute-commands.md#2-파일의-접근-권한-표기-방식)의 9자리 중 소유자 · 그룹 자리가 **누구에게** 적용되는지를 정한다.

```text
chown [옵션] 사용자계정 파일명또는디렉터리명
chgrp [옵션] 그룹 파일명또는디렉터리명
```

```text
oss@Ubuntu:~$ cp /etc/hosts .                 ← 시험용 파일 복사
oss@Ubuntu:~$ ls -l hosts
-rw-r--r-- 1 oss oss 225 9월 18 15:01 hosts
oss@Ubuntu:~$ sudo chown user4 hosts          ← 소유자 변경
oss@Ubuntu:~$ ls -l hosts
-rw-r--r-- 1 user4 oss 225 9월 18 15:01 hosts
oss@Ubuntu:~$ sudo chgrp user4 hosts          ← 소유 그룹 변경
oss@Ubuntu:~$ ls -l hosts
-rw-r--r-- 1 user4 user4 225 9월 18 15:01 hosts
```

- 파일의 소유자와 소유 그룹은 관리자 권한이 있어야 바꿀 수 있으므로 `sudo`를 붙인다.
- 💡 `chown user4:user4 hosts`처럼 `사용자:그룹`으로 쓰면 소유자와 그룹을 한 번에 바꿀 수 있고, `-R`은 디렉터리 아래를 모두 바꾼다.

---

## 연습문제

**01.** 다음 조건의 사용자 계정을 `useradd`로 만드는 명령을 쓰시오.

> 로그인 ID `kim`, 홈 디렉터리 `/home/kim`을 만들어 사용, UID 2010, GID 100, 기본 쉘 `/bin/bash`

<details><summary>풀이</summary>

```bash
$ sudo useradd -m -d /home/kim -u 2010 -g 100 -s /bin/bash kim
```

`-m`이 없으면 홈 디렉터리가 만들어지지 않는다. 계정 생성은 관리자 권한이 필요하므로 `sudo`를 붙인다.

</details>

**02.** `useradd`와 `adduser`의 차이를 쓰시오. 또 `useradd`의 기본값을 확인하는 명령과 그 기본값이 저장된 파일을 쓰시오.

<details><summary>풀이</summary>

- `useradd`는 옵션으로 지정한 것만 처리하는 저수준 명령이고, `adduser`는 홈 디렉터리 생성, 암호 설정, 사용자 정보 입력까지 **대화형으로** 진행한다.
- 기본값 확인: `useradd -D`, 저장 파일: `/etc/default/useradd`

</details>

**03.** 다음 일을 하는 명령을 쓰시오.

1. 사용자 `user1`의 UID를 1111로 바꾼다.
2. 로그인 ID `user1`을 `user111`로 바꾼다.
3. 사용자 `user2`의 비밀번호를 삭제한다.
4. 사용자 `user2`의 암호 유효 기간 설정 상태를 확인한다.
5. 사용자 `user2`의 암호 최대 사용 기간을 100일, 만료 전 경고를 5일로 설정한다.
6. 사용자 `user3`을 홈 디렉터리까지 함께 삭제한다.

<details><summary>풀이</summary>

1. `sudo usermod -u 1111 user1`
2. `sudo usermod -l user111 user1`
3. `sudo passwd -d user2`
4. `sudo chage -l user2`
5. `sudo chage -M 100 -W 5 user2`
6. `sudo userdel -r user3`

</details>

**04.** 계정 `user2`(UID 1002)를 `userdel user2`로 삭제했다. 시스템에 남아 있을 수 있는 것과, 그것을 정리하는 명령을 쓰시오.

<details><summary>풀이</summary>

- `-r` 없이 지웠으므로 **홈 디렉터리**가 남고, 홈 디렉터리 밖에 있는 **그 계정 소유의 파일**도 남는다.
- 정리 명령:

```bash
$ sudo rm -r /home/user2
$ sudo find / -user 1002 -exec rm -r {} \;
```

계정이 지워져 이름으로는 찾을 수 없으므로 UID(1002)로 찾는다.

</details>

**05.** 다음 일을 하는 명령을 쓰시오.

1. GID 3000인 그룹 `dev`를 만든다.
2. 그룹 `dev`의 이름을 `devteam`으로 바꾼다.
3. 사용자 `kim`을 그룹 `devteam`에 추가한다.
4. 사용자 `kim`을 그룹 `devteam`에서 뺀다.
5. 그룹 `devteam`을 삭제한다.

<details><summary>풀이</summary>

1. `sudo groupadd -g 3000 dev`
2. `sudo groupmod -n devteam dev`
3. `sudo gpasswd -a kim devteam`
4. `sudo gpasswd -d kim devteam`
5. `sudo groupdel devteam`

</details>

**06.** 사용자 `user1`(UID 1000)로 로그인한 뒤 `su user2`(UID 1001)를 실행했다. 이때 UID와 EUID를 쓰고, `whoami`의 출력을 쓰시오.

<details><summary>풀이</summary>

- UID는 로그인할 때 쓴 계정의 UID인 **1000**, EUID는 지금 명령을 수행하는 주체의 UID인 **1001**이다.
- `whoami`는 EUID의 이름을 출력하므로 `user2`가 나온다.

</details>

**07.** 다음 상황에 알맞은 명령을 쓰시오.

1. 지금 로그인한 사용자들이 각각 무엇을 실행 중인지 본다.
2. 시스템의 로그인 · 로그아웃 기록을 본다.
3. 마지막으로 부팅한 시각을 확인한다.
4. 현재 사용자의 UID, GID, 소속 그룹을 모두 본다.

<details><summary>풀이</summary>

1. `w`
2. `last`
3. `who -b`
4. `id`

</details>

**08.** `hosts` 파일의 소유자를 `user4`로, 소유 그룹을 `user4`로 바꾸는 명령을 쓰시오. 두 명령으로 하는 방법과 한 명령으로 하는 방법을 모두 쓰시오.

<details><summary>풀이</summary>

```bash
$ sudo chown user4 hosts
$ sudo chgrp user4 hosts
```

한 번에 바꾸려면 `sudo chown user4:user4 hosts`라고 쓴다.

</details>

---

[🏠 6주차 학습 가이드](README.md) · [◀ 6-1. 사용자 관리 개요](6-1-user-management.md) · 다음: [6-3. 파일 시스템 ▶](6-3-filesystem.md)
