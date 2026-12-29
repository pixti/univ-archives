# 6-4. LINUX 부팅과 종료

[🏠 6주차 학습 가이드](README.md) · [◀ 6-3. 파일 시스템](6-3-filesystem.md) · 다음 주차: [8주차 LINUX 개발 환경 (1) — Shell · vi 편집기 ▶](../week08-shell-vi-editor/README.md)

---

## 1. LINUX 시스템의 부팅 과정

![부팅 과정: Power ON, ROM BIOS(PC 부팅), Boot Loader, Kernel 초기화, systemd, login(LINUX 부팅)](images/boot-sequence.svg)

- Power ON → ROM BIOS까지는 **PC 부팅**, Boot Loader부터 login prompt까지는 **LINUX 부팅** 단계이다.
- 부트 로더가 불러오는 커널이 운영체제의 핵심이다(운영체제 [2-3](../../../computer-engineering/operating-systems/week02-os-introduction/2-3-kernel.md#1-커널이란)). 커널이 처음 실행하는 systemd(PID 1)가 모든 프로세스의 조상이 되고([운영체제 4-1](../../../computer-engineering/operating-systems/week04-process-thread/4-1-process.md#5-프로세스-계층-구조)), 부팅 중에 `/etc/fstab`에 적힌 파일 시스템을 자동으로 마운트한다([6-3](6-3-filesystem.md#4-파일-시스템-마운트)).

### 1.1 ROM-BIOS (Basic Input/Output System) 단계

1. **하드웨어 검사**: 메모리, 디스크, 키보드 등의 상태를 확인한다.
2. **부팅 장치 선택**: CMOS에 지정된 부팅 순서에 따라 장치에 접근한다.
3. **MBR 적재**: 부팅 장치의 첫 섹터에서 512 B를 읽어 메모리에 적재한다.
4. **부트 로더 적재**: MBR에서 부팅용 OS의 위치를 식별하고 메모리에 적재한다.

- **MBR**(Master Boot Record): 운영체제 부팅 프로그램(부트 로더)의 위치를 저장한다.

### 1.2 Boot Loader 단계

- 시스템에 여러 운영체제가 설치되어 있으면 부팅할 수 있는 운영체제 목록을 보여 주고 선택하도록 메뉴를 제공한다.
- **리눅스 커널을 메모리에 로딩**한다.
  - 로딩되는 커널은 `/boot/vmlinuz-버전명` 형태로 존재한다.
  - 대표적인 부트 로더: **GRUB**(GRand Unified Bootloader), **LILO**(LInux LOader)

```text
oss@Ubuntu:~$ ls -l /boot/vm*
/boot/vmlinuz -> vmlinuz-7.0.0-38-generic        ← 실제 로드될 커널에 대한 링크 파일
/boot/vmlinuz-7.0.0-30-generic
/boot/vmlinuz-7.0.0-38-generic
/boot/vmlinuz.old -> vmlinuz-7.0.0-30-generic    ← 이전 커널에 대한 링크 파일
```

### 1.3 Kernel Initialization 단계

- 시스템에 연결된 메모리, 디스크, 키보드, 마우스 등의 장치를 검사한다.
- 커널의 여러 기능을 제공하는 기본 프로세스와 스레드를 생성한다.
  - `ps` 명령으로 확인하면 **PID가 낮고 대괄호(`[]`)로 표시되는** 프로세스이다.
  - 커널 데몬들의 조상은 **`kthreadd`** 프로세스(PID 2)이다.

```text
oss@Ubuntu:~$ ps -ef | more
UID   PID  PPID  C STIME TTY  TIME     CMD
root    1     0  0 20:11 ?    00:00:03 /usr/lib/systemd --switched-root --system --deserialize=51
root    2     0  0 20:11 ?    00:00:00 [kthreadd]
root    3     2  0 20:11 ?    00:00:00 [pool_workqueue_release]
root    4     2  0 20:11 ?    00:00:00 [kworker/R-rcu_gp]
...
```

- 메모리에 올려진 프로세스의 정보는 `/proc/<PID>/status`로 확인할 수 있다.

### 1.4 systemd 서비스 단계

- 우분투는 기존의 **init** 스크립트를 대체하여 **systemd**를 사용한다(`man init`).
- 시스템 사용에 필요한 각종 서비스(**데몬**)를 실행한다.
- `/etc/init.d` 디렉터리에 있는 각종 스크립트를 실행한다.
- 실행 과정은 `dmesg` 명령이나 `/var/log/bootstrap.log` 파일로 확인한다.
- 실행된 서비스 목록은 `sudo systemctl -a`로 확인한다.

```text
oss@Ubuntu:~$ ls -lF /etc/init.d
-rwxr-xr-x 1 root root 5623 12월  1  2022 alsa-utils*
-rwxr-xr-x 1 root root 2055  9월 25  2023 anacron*
-rwxr-xr-x 1 root root 3740  7월 15  2024 apparmor*
...
```

### 1.5 init 프로세스의 런 레벨

- 시스템의 실행 단계를 7개로 구분하여 단계마다 쉘 스크립트를 실행하는데, 이 단계를 **런 레벨(Run Level)** 이라고 한다.
- 런 레벨별로 실행하는 스크립트 파일은 `/etc/init.d` 디렉터리에 있는 파일에 대한 **심볼릭 링크**이다(`ls -l /etc/rc2.d`).

| 런 레벨 | 의미 | 관련 스크립트 위치 |
|:-:|---|---|
| 0 | 시스템 종료 | `/etc/rc0.d` |
| 1, S | 응급 복구 모드 (단일 사용자 모드) | `/etc/rc1.d`, `/etc/rcS.d` |
| 2 | 다중 사용자 모드 | `/etc/rc2.d` |
| 3 | (다중 사용자 모드) | `/etc/rc3.d` |
| 4 | (다중 사용자 모드) | `/etc/rc4.d` |
| 5 | 그래피컬 다중 사용자 모드 | `/etc/rc5.d` |
| 6 | 재시작 | `/etc/rc6.d` |

---

## 2. LINUX 시스템의 종료

| 방법 | 명령 |
|---|---|
| `shutdown` 명령 사용 | `sudo shutdown now` |
| 런 레벨을 0이나 6으로 전환 | `sudo init 0` |
| `systemctl` 명령 사용 | `systemctl isolate poweroff.target` |
| `reboot` 명령 사용 | `reboot -p` |
| `halt` 명령 사용 | `halt -p` |
| `poweroff` 명령 사용 | `poweroff -p` |
| 전원(power) 끄기 | - |

---

## 3. LINUX 시스템의 데몬 프로세스

- 모든 데몬의 조상은 **systemd**와 **커널 스레드 데몬(`kthreadd`)** 이다.
- systemd 데몬들은 `pstree` 명령으로 그 구성을 확인할 수 있다.
- 커널 스레드 데몬은 `ps -eF` 명령의 결과에서 대괄호(`[]`)로 표시된다.

| 데몬 | 기능 |
|---|---|
| atd | 특정 시간에 실행하도록 예약한 명령을 실행 |
| crond | 주기적으로 실행하도록 예약한 명령을 실행 |
| dhcpd | 동적 IP 주소 부여 서비스 |
| httpd | 웹 서비스 제공 |
| lpd | 프린트 서비스 제공 |
| nfs | 네트워크 파일 시스템 |
| named | DNS 서비스 제공 |
| sendmail | 이메일 서비스 제공 |
| smtpd | 메일 전송 서비스 제공 |
| popd | 기본 편지함 서비스 제공 |
| routed | 라우팅 테이블 서비스 제공 |
| smb | 삼바 서비스 제공 |
| syslogd | 로그 기록 서비스 제공 |
| sshd | 원격 보안 접속 서비스 제공 |
| ftpd | 파일 송수신 서비스 제공 |
| ntpd | 시간 동기화 서비스 제공 |
| in.telnetd | 원격 접속 서비스 제공 |

- 💡 데몬 이름은 대부분 **`d`(daemon)** 로 끝난다.

---

## 연습문제

**01.** 리눅스 시스템의 부팅 과정 여섯 단계를 순서대로 쓰고, PC 부팅과 LINUX 부팅으로 나누시오.

<details><summary>풀이</summary>

Power ON → ROM BIOS → Boot Loader → Kernel Initialization → systemd Service → login prompt

- **PC 부팅**: Power ON \~ ROM BIOS
- **LINUX 부팅**: Boot Loader \~ login prompt

</details>

**02.** ROM-BIOS 단계에서 하는 일을 순서대로 쓰고, MBR이 무엇인지 쓰시오.

<details><summary>풀이</summary>

1. 하드웨어 검사(메모리, 디스크, 키보드 등)
2. CMOS에 지정된 부팅 순서에 따라 부팅 장치 선택
3. 부팅 장치의 첫 섹터 512 B(MBR)를 읽어 메모리에 적재
4. MBR에서 부트 로더의 위치를 찾아 메모리에 적재

**MBR**(Master Boot Record)은 부트 로더의 위치를 저장한 부팅 장치의 첫 섹터이다.

</details>

**03.** 부트 로더가 하는 일 두 가지와 대표적인 부트 로더 두 가지를 쓰시오. 또 로딩되는 커널 파일의 위치를 쓰시오.

<details><summary>풀이</summary>

- 하는 일: 여러 운영체제가 설치되어 있으면 **선택 메뉴**를 보여 주고, **리눅스 커널을 메모리에 로딩**한다.
- 대표 부트 로더: **GRUB**, **LILO**
- 커널 파일: `/boot/vmlinuz-버전명` (`/boot/vmlinuz`는 실제 로드할 커널을 가리키는 링크)

</details>

**04.** 모든 프로세스와 데몬의 조상이 되는 두 프로세스의 이름과 PID를 쓰시오. 또 `ps -ef`에서 커널 스레드를 알아보는 방법을 쓰시오.

<details><summary>풀이</summary>

- **systemd**(PID 1), **kthreadd**(PID 2)
- 커널 스레드는 PID가 낮고 이름이 **대괄호(`[]`)** 로 표시된다.

</details>

**05.** 런 레벨 0, 1, 5, 6의 의미를 쓰시오. 또 런 레벨별 스크립트 파일은 어떤 파일인지 쓰시오.

<details><summary>풀이</summary>

- 0: 시스템 종료
- 1(S): 응급 복구 모드(단일 사용자 모드)
- 5: 그래피컬 다중 사용자 모드
- 6: 재시작

런 레벨별 스크립트(`/etc/rcN.d`)는 `/etc/init.d`에 있는 스크립트를 가리키는 **심볼릭 링크**이다.

</details>

**06.** 리눅스를 종료하는 명령을 세 가지 쓰시오.

<details><summary>풀이</summary>

`sudo shutdown now`, `sudo init 0`, `systemctl isolate poweroff.target`, `poweroff -p`, `halt -p` 중 세 가지

</details>

**07.** 다음 데몬이 제공하는 서비스를 쓰시오.

> crond, sshd, httpd, named, syslogd

<details><summary>풀이</summary>

- crond: 주기적으로 실행하도록 예약한 명령 실행
- sshd: 원격 보안 접속
- httpd: 웹 서비스
- named: DNS 서비스
- syslogd: 로그 기록

</details>

**08.** 부팅 중에 커널이 실행한 서비스 과정을 확인하는 방법과, 실행된 서비스 목록을 보는 명령을 쓰시오.

<details><summary>풀이</summary>

- 실행 과정: `dmesg` 명령 또는 `/var/log/bootstrap.log` 파일
- 서비스 목록: `sudo systemctl -a`

</details>

---

[🏠 6주차 학습 가이드](README.md) · [◀ 6-3. 파일 시스템](6-3-filesystem.md) · 다음 주차: [8주차 LINUX 개발 환경 (1) — Shell · vi 편집기 ▶](../week08-shell-vi-editor/README.md)
