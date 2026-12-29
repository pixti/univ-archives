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
  - BIOS → MBR → 부트 로더(GRUB) → 커널 초기화(`kthreadd`) → systemd 서비스 → 로그인 순서이다.
  - 런 레벨 0은 종료, 1은 단일 사용자, 6은 재시작이다.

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
