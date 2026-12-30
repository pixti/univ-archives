# Week 06: LINUX 명령 (2) — 사용자 · 파일 시스템 · 부팅

[🏠 오픈소스소프트웨어](../README.md) · **6주차 학습 가이드** · 📑 [6-1](6-1-user-management.md) · [6-2](6-2-user-group-commands.md) · [6-3](6-3-filesystem.md) · [6-4](6-4-boot-shutdown.md)

[◀ 4-4. 프로세스 관리 명령](../week04-file-process-commands/4-4-process-commands.md) · 다음: [6-1. LINUX 사용자 관리 개요 ▶](6-1-user-management.md)

오픈소스소프트웨어 6주차 정리이다. 사용자 계정 파일과 사용자 · 그룹 관리 명령, 파일 시스템과 마운트, 디스크 명령, 리눅스의 부팅과 종료를 다룬다.

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 6-1 | [사용자 관리 개요](6-1-user-management.md) | `/etc/passwd` `/etc/shadow` `/etc/group` `/etc/gshadow` `/etc/login.defs`, `sudo`와 `su` |
| 6-2 | [사용자 · 그룹 관리 명령](6-2-user-group-commands.md) | `useradd` `adduser` `usermod` `passwd` `chage` `userdel`, `groupadd` `groupmod` `groupdel` `gpasswd` `newgrp`, `who` `w` `last` `whoami` `id`, UID와 EUID, `chown` `chgrp` |
| 6-3 | [파일 시스템](6-3-filesystem.md) | 파일 시스템 종류, ext1\~4와 XFS, 가상 파일 시스템, 마운트와 `/etc/fstab`, `mount` `umount` `fdisk` `df` `du` `fsck` `e2fsck` `badblocks` |
| 6-4 | [부팅과 종료](6-4-boot-shutdown.md) | BIOS → 부트 로더 → 커널 초기화 → systemd, 런 레벨, 종료 명령, 데몬 프로세스 |

## 핵심 정리

- **계정 파일**
  - `/etc/passwd`는 `로그인ID:x:UID:GID:설명:홈:셸`의 7개 항목이다.
  - 암호는 `/etc/shadow`, 그룹 정보는 `/etc/group`, 그룹 암호는 `/etc/gshadow`에 있다.
  - UID 0은 root이고, 일반 사용자는 1000번부터 받는다.
- **sudo와 su**
  - `sudo`는 다른 계정(주로 root)의 권한을 빌려 명령 하나를 실행한다.
  - `su`는 다른 계정으로 전환하며, `su -`는 그 사용자의 환경까지 바꾼다.
- **UID와 EUID**
  - UID는 로그인한 계정, EUID는 지금 명령을 수행하는 주체이다.
  - `su`로 전환하면 둘이 달라진다.
- **파일 시스템**
  - ext3부터 저널링을 지원한다. ext4는 블록 그룹으로 관리하며 1 EB 이상을 지원한다.
  - 마운트는 파일 시스템을 디렉터리에 연결하는 것이고, 부팅할 때 자동으로 마운트하려면 `/etc/fstab`에 적는다.
- **디스크 명령**
  - `df`는 파일 시스템별, `du`는 디렉터리별 사용량을 본다. `-h`는 알기 쉬운 단위이다.
  - `fsck`는 파일 시스템을 점검 · 복구하고, `badblocks`는 배드 블록을 검사한다.
- **부팅 순서**
  - BIOS → MBR → 부트 로더(GRUB) → 커널 초기화(`kthreadd`, PID 2) → `systemd` 서비스(PID 1) → 로그인 순서이다.
  - 런 레벨 0은 종료, 1/S는 단일 사용자, 2\~4는 다중 사용자, 5는 그래피컬 다중 사용자, 6은 재시작이다.

## 상황별 명령

### 사용자 · 그룹 · 소유권

| 하고 싶은 일 | 명령 |
|---|---|
| 홈 디렉터리와 함께 계정 만들기 | `sudo useradd -m -d /home/user2 user2` |
| UID · GID · 쉘을 지정하여 계정 만들기 | `sudo useradd -m -u 2000 -g 100 -s /bin/sh user3` |
| 대화형으로 계정 만들기 | `sudo adduser 사용자` (`--uid`, `--gid`, `--home`, `--shell`) |
| 계정 생성 기본값 확인 (`/etc/default/useradd`) | `useradd -D` |
| UID / 로그인 이름 / 홈 디렉터리 바꾸기 | `sudo usermod -u` / `-l 새이름 옛이름` / `-d` |
| 비밀번호 바꾸기 / 삭제 | `passwd` (`sudo passwd 사용자`) / `sudo passwd -d 사용자` |
| 비밀번호 유효 기간 확인 · 설정 | `sudo chage -l 사용자`, `chage -m` `-M` `-W` `-I` `-E` |
| 계정 삭제 / 홈 디렉터리까지 삭제 | `sudo userdel 사용자` / `sudo userdel -r 사용자` |
| 삭제된 UID 소유 파일 전체 찾아 지우기 | `sudo find / -user UID -exec rm -r {} \; &` |
| 그룹 만들기 (GID 지정) | `sudo groupadd -g 3000 그룹`, `sudo addgroup --gid 4000 그룹` |
| 그룹의 GID(중복 허용 `-o`) / 이름 바꾸기 / 삭제 | `sudo groupmod -g GID [-o] 그룹` / `-n 새이름 옛이름` / `sudo groupdel 그룹` |
| 그룹에 멤버 추가 / 삭제 / 암호 설정 · 제거 | `sudo gpasswd -a 사용자 그룹` / `-d` / `sudo gpasswd [-r] 그룹` |
| 현재 소속 기본 그룹을 바꾸기 (새 쉘 열림) | `newgrp 그룹` |
| 로그인한 사용자 보기 (제목 `-H`, 수 `-q`, 부팅 `-b`) / 작업까지 / 기록 | `who [-H \| -q \| -b]` / `w [사용자]` / `last` |
| 현재 유효 사용자(EUID) / UID · GID 전체 / 소속 그룹 | `whoami` / `id` (`-u`, `-g`, `-G`, `-n`) / `groups [사용자]` |
| root 권한으로 명령 하나 실행 / 다른 사용자로 전환 (환경 포함 `-`) | `sudo 명령` (`sudo -i -u 사용자`) / `su 사용자`, `su - 사용자` |
| 파일 소유자(`소유자:그룹`, 하위 `-R`) / 소유 그룹 바꾸기 | `sudo chown [-R] 사용자[:그룹] 파일` / `sudo chgrp 그룹 파일` |

### 파일 시스템 · 디스크 · 부팅 · 종료

| 하고 싶은 일 | 명령 |
|---|---|
| 지원하는 파일 시스템 목록 확인 (`nodev`는 가상 파일 시스템) | `cat /proc/filesystems` |
| 현재 마운트 정보 보기 / 장치 연결 / 해제 | `mount` / `mount [-t 종류] /dev/sdb1 /mnt` / `umount /mnt` |
| 부팅 시 자동 마운트 설정 | `/etc/fstab`에 설정 (`<fs> <mount> <type> <opts> <dump> <pass>`) |
| 디스크 파티션 정보 보기 | `sudo fdisk -l /dev/sda` |
| 파일 시스템별 사용량 · 남은 공간 / 디렉터리 용량 합계 | `df -h` (`df -Th`, `df -a`) / `du -sh 디렉터리` |
| 파일 시스템 점검 · 복구 / ext 점검 / 배드 블록 검사 | `sudo fsck [-f\|-a] /dev/sda1` / `sudo e2fsck /dev/sda1` / `sudo badblocks -v /dev/sda1` |
| 부팅 로그 / 실행된 systemd 서비스 목록 확인 | `dmesg` / `sudo systemctl -a` |
| 시스템 즉시 종료 | `sudo shutdown now`, `sudo init 0`, `poweroff`, `halt -p`, `systemctl isolate poweroff.target` |
| 재부팅 | `sudo shutdown -r now`, `sudo init 6`, `reboot` |

## 헷갈리는 명령 비교

| 비교 | 차이 |
|---|---|
| `chown` vs `chgrp` | `chown`은 파일의 소유자(또는 `소유자:그룹`)를, `chgrp`은 소유 그룹만 변경한다. |
| `useradd` vs `adduser` | `useradd`는 옵션으로 지정하고(`-m` 없으면 홈 디렉터리 없음), `adduser`는 대화형으로 홈 디렉터리와 암호까지 설정한다. |
| `userdel` vs `userdel -r` | `-r`이 있어야 홈 디렉터리까지 삭제된다. |
| `sudo` vs `su` | `sudo`는 다른 계정(root)의 **권한만 빌려** 명령 하나를 실행하고 **자기 암호**를 묻는다. `su`는 **사용자 계정을 전환**하며 **전환할 계정의 암호**를 묻는다. |
| `su` vs `su -` | `su`는 현재 환경과 작업 디렉터리를 유지한 채 계정만 바꾸고, `su -`는 전환한 사용자의 환경과 홈 디렉터리까지 함께 적용한다. |
| `df` vs `du` | `df`는 **파일 시스템 전체**의 사용량과 남은 공간, `du`는 **디렉터리** 단위 사용량이다. |

## 과제 #4: LINUX 명령 설명

다음 명령들이 각각 어떤 목적으로 실행될 수 있는지 설명하고, 실행 결과를 포함한 과제 보고서(`이름_학번_04.odt`)를 제출한다. 예제들을 수행한 뒤에 실행하며, 과제 #3의 보고서 양식을 따른다.

```bash
$ cat /etc/passwd | grep "user4\|user5\|user6"   # (1)
$ grep "user4\|user5\|user6" /etc/passwd          # (2)
$ cat /proc/1/status | grep Name                  # (3)
$ ps -eF | grep "\]$"                             # (4)
```

1. `/etc/passwd`에서 `user4`, `user5`, `user6` 중 하나가 들어 있는 행을 출력한다. → 여러 사용자 계정의 **생성 현황**을 확인한다.
2. (1)과 같은 결과를 `cat`과 파이프 없이 `grep`만으로 얻는다.
3. PID 1번 프로세스의 상태 정보에서 이름 행을 출력한다. → PID 1이 **systemd**임을 확인한다.
4. 행이 `]`로 끝나는 프로세스만 출력한다. → 대괄호로 표시되는 **커널 데몬 프로세스만** 출력한다.

- `grep` 패턴의 `\|`는 "또는(OR)"을 뜻한다. `\]$`의 `$`는 "행의 끝"이고, `\]`는 대괄호 문자 자체를 뜻한다.

---

[🏠 오픈소스소프트웨어](../README.md) · **6주차 학습 가이드** · 📑 [6-1](6-1-user-management.md) · [6-2](6-2-user-group-commands.md) · [6-3](6-3-filesystem.md) · [6-4](6-4-boot-shutdown.md)

[◀ 4-4. 프로세스 관리 명령](../week04-file-process-commands/4-4-process-commands.md) · 다음: [6-1. LINUX 사용자 관리 개요 ▶](6-1-user-management.md)
