# 6-3. LINUX 파일 시스템

[🏠 6주차 학습 가이드](README.md) · [◀ 6-2. 사용자 · 그룹 관리 명령](6-2-user-group-commands.md) · 다음: [6-4. 부팅과 종료 ▶](6-4-boot-shutdown.md)

---

## 1. 파일 시스템

- **파일 시스템**은 파일과 디렉터리의 집합을 구조적으로 관리하는 체계이다.
- 리눅스가 지원하는 파일 시스템은 `/proc/filesystems`에서 확인한다.

| 파일 시스템 | 기능 |
|---|---|
| ext1\~4, xfs | 리눅스 고유의 디스크 기반 파일 시스템 |
| msdos | MS-DOS 파티션을 사용하기 위한 파일 시스템 |
| iso9660 | CD-ROM, DVD의 표준 파일 시스템 (읽기 전용으로 사용) |
| nfs | 원격 서버의 디스크를 연결할 때 사용 (network file system) |
| ufs | 유닉스 표준 파일 시스템 (unix file system) |
| vfat | 윈도 95, 98, NT를 지원하기 위한 파일 시스템 |
| hpfs | HPFS 지원을 위한 파일 시스템 (high performance file system) |
| ntfs | 윈도의 NTFS를 지원하기 위한 파일 시스템 |
| sysv | 유닉스 시스템 V를 지원하기 위한 파일 시스템 |
| hfs | Mac 컴퓨터의 hfs를 지원하기 위한 파일 시스템 |

- `cat /proc/filesystems` 결과에서 **`nodev`** 는 해당 파일 시스템이 블록 장치와 연결되어 있지 않다는 뜻으로, **가상 파일 시스템**을 의미한다.

---

## 2. 리눅스 고유의 디스크 기반 파일 시스템

| 파일 시스템 | 발표 | 특징 |
|---|---|---|
| **ext**(ext1, Extended File System) | 1992.4 | 파일 시스템 최대 크기 2 GB, 파일 이름 길이 255 B까지 지원. inode 갱신, 단편화(fragmentation) 등 여러 문제로 현재는 사용하지 않는다. |
| **ext2** | 1993.1 | ext의 문제를 대부분 해결했다. 이론적인 최대 크기는 32 TB이다. |
| **ext3** | 2001.11 | ext2와 호환되며 **저널링(journaling)** 기능을 도입하여 복구 기능을 강화했다. 최대 크기는 블록 크기에 따라 2\~32 TB이다. |
| **ext4** | 2008.12 | ext2, ext3와의 호환성을 유지한다. 일반적인 블록(4 KB)들의 그룹(**블록 그룹**)으로 관리한다. 1 EB(1,024 PB) 이상의 볼륨과 16 TB 이상의 파일을 지원한다. |
| **XFS**(eXtended File System) | 1993 | 실리콘그래픽스가 개발한 고성능 저널링 파일 시스템. 2000년 5월 GNU GPL로 공개되었고, 2001년 리눅스에 이식되어 현재 대부분의 배포판에서 지원한다. 64 bit 파일 시스템으로 최대 16 EB까지 지원한다. |

- **블록**: 데이터를 한 번에 읽고 쓸 수 있는 디스크의 논리적인 저장 단위
- **블록 그룹**: 디스크를 효율적으로 사용하기 위해 저장 장치를 논리적인 블록의 집합으로 구분한 것
- 💡 **저널링**: 파일 시스템을 바꾸기 전에 바꿀 내용을 저널(로그)에 먼저 기록해 두는 방식이다. 갑자기 전원이 꺼져도 저널을 보고 빠르게 복구할 수 있다.

---

## 3. 특수 용도의 가상 파일 시스템

목적이 정해져 있는 가상의 파일 시스템이다.

| 파일 시스템 | 기능 |
|---|---|
| swap | 스왑 영역을 관리하기 위한 파일 시스템. 우분투 17.04부터는 스왑 파일 시스템 대신 **스왑 파일**을 사용한다. |
| tmpfs | temporary file system. 메모리에 임시 파일을 저장하기 위한 파일 시스템으로, 시스템을 재시작할 때마다 기존 내용이 없어진다. (`/run` 디렉터리) |
| proc | process file system. 커널의 현재 상태를 나타내는 파일을 가지고 있다. (`/proc` 디렉터리) |
| ramfs | RAM 디스크를 지원하는 파일 시스템. 고속 처리를 목적으로 사용한다. |
| rootfs | root file system. 시스템 초기화 및 관리에 필요한 내용을 관리한다. (`/` 디렉터리) |

---

## 4. 파일 시스템 마운트

- **마운트(mount)**: 파일 시스템을 디렉터리 계층 구조의 특정 디렉터리에 연결하는 것
- **마운트 포인트(mount point)**: 파일 시스템이 연결되는 디렉터리
- **`/etc/fstab`**: 파일 시스템 마운트 설정 파일. 리눅스가 부팅할 때 자동으로 마운트되게 하려면 여기에 설정한다.

![새 디스크 /dev/sdb1의 파일 시스템을 루트 파일 시스템의 /mnt/hdd1 디렉터리에 연결하는 마운트](images/mount.svg)

```text
oss@Ubuntu:~$ cat /etc/fstab
<file system>                                         <mount point> <type> <options> <dump> <pass>
/dev/disk/by-uuid/0f7cb1ed-6b0a-46d6-a03d-5e04ade0ec7e  /             ext4   defaults  0      1
```

| 항목 | 의미 |
|---|---|
| file system | 마운트할 장치 |
| mount point | 연결할 디렉터리 |
| type | 파일 시스템 종류 |
| options | 마운트 옵션 |
| dump | 덤프 관련 설정. 0: dump 불가, 1: dump 가능 |
| pass | 점검 옵션. 0: 부팅할 때 `fsck` 안 함, 1: 루트 파일 시스템, 2: 루트 이외의 파일 시스템 |

- 운영체제 [14-2](../../../computer-engineering/operating-systems/week14-file-system/14-2-partition-file-structure.md#11-파티션-partition)에서 파티션(디스크를 논리적으로 나눔) → 포맷(파티션에 파일 시스템을 만듦) → 마운트(디렉터리 트리에 연결)의 순서를 개념으로 배운다.

### 마운트 관련 명령: `mount`, `umount`

```text
mount [옵션] [장치명 또는 마운트 포인트]
umount [옵션] 장치명 또는 마운트 포인트
```

| 명령 | 의미 |
|---|---|
| `mount` | 현재 마운트되어 있는 정보를 출력한다. |
| `mount /dev/sdb1 /mnt` | 장치 `/dev/sdb1`을 `/mnt`에 마운트한다. |
| `mount -t iso9660 /dev/cdrom /mnt/cdrom` | `-t`로 파일 시스템 종류를 지정하여 CD-ROM을 마운트한다. |
| `umount /dev/sdb1` | 장치명으로 마운트를 해제한다. |
| `umount /mnt` | 마운트 포인트로 마운트를 해제한다. |

- 💡 **참고**: `/dev/sda1`의 `/mnt/hdd1`에 `/dev/sdb1`을 마운트하면, `/mnt/hdd1` 아래에서 `/dev/sdb1`의 파일(`hosts`, `lost+found`)이 보인다. 마운트를 해제하면 연결이 끊어져 그 파일들은 더 이상 `/mnt/hdd1`에서 보이지 않는다.

---

## 5. 디스크 관련 명령

### 5.1 디스크 파티션: `fdisk`

```text
fdisk [옵션] [장치명]
```

- 디스크 파티션을 생성, 삭제하고 정보를 본다.

```text
oss@Ubuntu:~$ sudo fdisk -l /dev/sda          ← -l: 파티션 정보 출력
Disk /dev/sda: 25 GiB, 26843545600 bytes, 52428800 sectors
Disk model: VBOX HARDDISK
Units: sectors of 1 * 512 = 512 bytes
Sector size (logical/physical): 512 bytes / 512 bytes
I/O size (minimum/optimal): 512 bytes / 512 bytes
Disklabel type: gpt
Disk identifier: DD1771B3-6547-4A8E-AF60-59CC7C06F868
Device     Start      End  Sectors Size Type
/dev/sda1   2048     4095     2048   1M BIOS boot
/dev/sda2   4096 52426751 52422656  25G Linux filesystem
```

- ⚠ **주의**: 새로운 디스크를 추가하지 않고 사용 중인 디스크의 파티션을 바꾸면 시스템 오류가 발생한다.

### 5.2 디스크 사용량: `df`, `du`

| 명령 | 대상 | 의미 |
|---|---|---|
| `df` | **파일 시스템별** | 디스크 사용량을 확인한다. |
| `df -a` | | 모든 파일 시스템을 대상으로 출력한다. |
| `df -k` / `df -m` | | 사용량을 KB / MB 단위로 출력한다. |
| `df -h` | | 사용량을 알기 쉬운 단위(K, M, G)로 출력한다. |
| `df -Th` | | 파일 시스템의 종류(Type)도 함께 출력한다. |
| `du` | **디렉터리나 사용자별** | 디스크 사용량을 확인한다(하위 디렉터리마다 출력). |
| `du -s` | | 전체 디스크 사용량(합계)만 출력한다. |
| `sudo du -s /etc` | | `/etc`의 전체 사용량을 출력한다. |
| `du -sh ~oss` | | 특정 사용자(홈 디렉터리)의 사용량을 알기 쉬운 단위로 출력한다. |

- ★ `df`(disk free)는 **파일 시스템 전체**의 사용량 · 남은 공간을, `du`(disk usage)는 **특정 디렉터리**가 차지한 용량을 본다.

### 5.3 파일 시스템 점검: `fsck`, `e2fsck`, `badblocks`

| 명령 | 의미 |
|---|---|
| `fsck [옵션] [장치명]` | 파일 시스템을 점검하고 자동 복구한다. |
| `e2fsck [옵션] [장치명]` | 확장 파일 시스템(ext2, ext3, ext4)을 점검한다. |
| `badblocks [옵션] 장치명` | 배드 블록을 검사한다. |

```text
oss@Ubuntu:~$ sudo fsck /dev/sr0
oss@Ubuntu:~$ sudo fsck /dev/sda1
oss@Ubuntu:~$ sudo fsck -f /dev/sda1             ← 강제 검사
oss@Ubuntu:~$ sudo fsck -fa /dev/sda1            ← 자동 복구
oss@Ubuntu:~$ sudo e2fsck /dev/sda1
oss@Ubuntu:~$ sudo e2fsck -f /dev/sda1           ← 강제 검사
oss@Ubuntu:~$ sudo badblocks /dev/sda1
oss@Ubuntu:~$ sudo badblocks -v /dev/sda1        ← 자세히 출력
oss@Ubuntu:~$ sudo badblocks -o bad.out /dev/sda1 ← 결과를 파일로 저장
```

---

## 연습문제

**01.** ext2, ext3, ext4의 차이를 한 가지씩 쓰시오. 또 저널링이 무엇인지 설명하시오.

<details><summary>풀이</summary>

- **ext2**: ext의 문제(inode 갱신, 단편화 등)를 대부분 해결했다.
- **ext3**: ext2와 호환되면서 **저널링**을 도입해 복구 기능을 강화했다.
- **ext4**: ext2 · ext3와 호환되며 **블록 그룹**으로 관리하고, 1 EB 이상의 볼륨과 16 TB 이상의 파일을 지원한다.
- **저널링**: 파일 시스템을 바꾸기 전에 바꿀 내용을 저널(로그)에 먼저 기록해 두는 방식이다. 갑자기 전원이 꺼져도 저널을 보고 빠르게 복구할 수 있다.

</details>

**02.** 다음 가상 파일 시스템의 용도를 쓰시오.

1. proc
2. tmpfs
3. swap

<details><summary>풀이</summary>

1. 커널의 현재 상태를 나타내는 파일을 가진다(`/proc`).
2. 메모리에 임시 파일을 저장하며, 재시작하면 내용이 없어진다(`/run`).
3. 스왑 영역을 관리한다(우분투 17.04부터는 스왑 파일을 쓴다).

</details>

**03.** 마운트와 마운트 포인트를 설명하고, 부팅할 때 자동으로 마운트되게 하려면 어느 파일에 설정하는지 쓰시오.

<details><summary>풀이</summary>

- **마운트**: 파일 시스템을 디렉터리 계층 구조의 특정 디렉터리에 연결하는 것
- **마운트 포인트**: 파일 시스템이 연결되는 디렉터리
- 자동 마운트 설정 파일: `/etc/fstab`

</details>

**04.** 다음 일을 하는 명령을 쓰시오.

1. 현재 마운트되어 있는 정보를 본다.
2. USB 장치 `/dev/sdb1`을 `/mnt/usb`에 마운트한다.
3. CD-ROM `/dev/cdrom`을 파일 시스템 종류를 iso9660으로 지정하여 `/mnt/cdrom`에 마운트한다.
4. `/mnt/usb`의 마운트를 해제한다.

<details><summary>풀이</summary>

1. `mount`
2. `sudo mount /dev/sdb1 /mnt/usb`
3. `sudo mount -t iso9660 /dev/cdrom /mnt/cdrom`
4. `sudo umount /mnt/usb` (또는 `sudo umount /dev/sdb1`)

</details>

**05.** `/etc/fstab`의 다음 줄에서 각 항목의 의미를 쓰시오.

```text
/dev/sdb1  /data  ext4  defaults  0  2
```

<details><summary>풀이</summary>

- `/dev/sdb1`: 마운트할 장치
- `/data`: 마운트 포인트
- `ext4`: 파일 시스템 종류
- `defaults`: 마운트 옵션
- `0`: dump 불가
- `2`: 부팅할 때 `fsck`로 점검하며, 루트가 아닌 파일 시스템이다(루트는 1, 점검하지 않으면 0).

</details>

**06.** `df`와 `du`의 차이를 쓰고, 다음 일을 하는 명령을 쓰시오.

1. 파일 시스템별 사용량을 종류와 함께 알기 쉬운 단위로 출력한다.
2. 사용자 `oss`의 홈 디렉터리 전체 사용량을 알기 쉬운 단위로 출력한다.

<details><summary>풀이</summary>

- `df`는 **파일 시스템 전체**의 사용량과 남은 공간을, `du`는 **특정 디렉터리**가 차지한 용량을 본다.

1. `df -Th`
2. `du -sh ~oss`

</details>

**07.** 다음 일을 하는 명령을 쓰시오.

1. `/dev/sda1`의 파티션 정보를 출력한다.
2. `/dev/sda1`의 파일 시스템을 강제로 점검하고 자동 복구한다.
3. `/dev/sda1`의 배드 블록을 검사하여 결과를 `bad.out`에 저장한다.

<details><summary>풀이</summary>

1. `sudo fdisk -l /dev/sda1` (디스크 전체는 `sudo fdisk -l /dev/sda`)
2. `sudo fsck -fa /dev/sda1`
3. `sudo badblocks -o bad.out /dev/sda1`

</details>

---

[🏠 6주차 학습 가이드](README.md) · [◀ 6-2. 사용자 · 그룹 관리 명령](6-2-user-group-commands.md) · 다음: [6-4. 부팅과 종료 ▶](6-4-boot-shutdown.md)
