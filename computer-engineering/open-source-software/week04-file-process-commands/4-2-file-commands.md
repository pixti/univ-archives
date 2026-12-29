# 4-2. 파일 관련 명령

[🏠 4주차 학습 가이드](README.md) · [◀ 4-1. LINUX 파일 개요](4-1-linux-files.md) · 다음: [4-3. 파일 속성 명령 ▶](4-3-file-attribute-commands.md)

---

## 명령 한눈에 보기

| 하는 일 | 명령 | 자주 쓰는 옵션 |
|---|---|---|
| 현재 디렉터리 확인 | `pwd` | - |
| 디렉터리 이동 | `cd [디렉터리]` | 인자 없으면 홈으로 |
| 디렉터리 내용 확인 | `ls [옵션] [디렉터리(파일)]` | `-a` `-d` `-l` `-R` `-F` `-i` |
| 디렉터리 생성 | `mkdir [옵션] 디렉터리` | `-p` 중간 디렉터리까지 |
| 빈 디렉터리 삭제 | `rmdir [옵션] 디렉터리` | `-p` 상위 디렉터리까지 |
| 파일 내용 연속 출력 | `cat [옵션] 파일` | `-n` 행 번호 |
| 파일 내용 화면 단위 출력 | `more [옵션] 파일`, `less 파일` | `more -10` |
| 파일 앞부분 / 뒷부분 출력 | `head [옵션] 파일`, `tail [옵션] 파일` | `-n`(행 수), `tail -f` |
| 파일 · 디렉터리 복사 | `cp [옵션] 원본 대상` | `-i` 덮어쓰기 확인, `-r` 디렉터리 |
| 이동 · 이름 변경 | `mv [옵션] 원본 대상` | `-i` 덮어쓰기 확인 |
| 삭제 | `rm [옵션] 파일(디렉터리)` | `-i` 확인, `-r` 디렉터리 |
| 링크 생성 | `ln [옵션] 원본 링크` | `-s` 심볼릭 링크 |
| 빈 파일 생성, 수정 시간 변경 | `touch [옵션] 파일` | `-t` 시간 지정 |
| 파일 내용 검색 | `grep [옵션] 패턴 파일` | `-l` 파일명만, `-n` 행 번호 |
| 파일 찾기 | `find [경로] [검색 조건] [동작]` | `-name` `-user` `-type` `-size` `-exec` `-ok` |
| 명령 위치 찾기 | `whereis [옵션] 파일`, `which 명령` | - |

---

## 1. 현재 디렉터리 확인과 이동: `pwd`, `cd`

- `pwd`(print working directory): 현재 작업 디렉터리의 절대 경로를 출력한다.
- `cd [디렉터리]`(change directory): 디렉터리를 이동한다. **인자 없이 `cd`만 입력하면 홈 디렉터리로** 이동한다.

```text
oss@Ubuntu:~$ cd /etc              ← 절대 경로로 이동
oss@Ubuntu:/etc$ cd /usr/lib
oss@Ubuntu:/usr/lib$ cd ./../..    ← 상대 경로: 현재 → 상위 → 상위 = /
oss@Ubuntu:/$ cd                   ← 홈 디렉터리로
oss@Ubuntu:~$ pwd
/home/oss
```

---

## 2. 디렉터리 내용 확인: `ls`

```text
ls [옵션] [디렉터리(파일)]
```

| 옵션 | 의미 |
|---|---|
| `-a` | 숨김 파일을 포함하여 모든 파일을 표시한다(display list all files). |
| `-d` | 디렉터리 자체의 정보를 표시한다(display directory information). |
| `-l` | 파일의 상세 정보를 표시한다(display file details). |
| `-R` | 하위 디렉터리까지 재귀적으로 표시한다(list subdirectories recursively). |
| `-F` | 파일 종류를 기호로 표시한다. `/` 디렉터리, `@` 심볼릭 링크, `*` 실행 파일 |
| `-i` | inode 번호를 표시한다. |

```text
oss@Ubuntu:~$ ls -a
oss@Ubuntu:~$ ls -d /*
oss@Ubuntu:~$ ls -l /*
oss@Ubuntu:~$ ls -R /
oss@Ubuntu:~$ ls -aF /
```

- 💡 `ls`의 심볼릭 링크 파일로 `dir`, `vdir`가 있다.

### 파일 상세 정보(`ls -l`)의 의미

![ls -l 출력의 각 필드: 파일 종류, 접근 권한, 하드 링크 수, 소유자, 소속 그룹, 크기, 수정 시간, 파일명](images/ls-l-fields.svg)

| 종류 기호 | 의미 |
|---|---|
| `-` | 일반 파일 |
| `d` | 디렉터리 파일 |
| `l` | 심볼릭 링크 파일 |
| `b` | **블록** 단위로 읽고 쓰는 장치 파일 (예: 하드디스크) |
| `c` | **문자** 단위로 읽고 쓰는 문자 장치 파일 (예: 터미널, 키보드) |
| `p` | 파이프 파일 (프로세스 간 통신에 사용되는 특수 파일) |
| `s` | 소켓 파일 (네트워크 통신에 사용되는 특수 파일) |


---

## 3. 디렉터리 생성과 삭제: `mkdir`, `rmdir`

```text
mkdir [옵션] 디렉터리
rmdir [옵션] 디렉터리
```

| 명령 | 의미 |
|---|---|
| `mkdir dir1` | 디렉터리 `dir1`을 만든다. |
| `mkdir dir2 dir3 dir4` | 여러 디렉터리를 한 번에 만든다. |
| `mkdir -p dir5/dir6/dir7` | `-p`(parents): 중간 경로의 디렉터리가 없으면 함께 만든다. |
| `rmdir dir1` | **빈** 디렉터리를 삭제한다. |
| `rmdir dir5` | `dir5` 안에 `dir6`이 있으므로 **삭제에 실패한다**(failed to remove). |
| `rmdir -p dir5/dir6/dir7` | `-p`: `dir7`을 지운 뒤 비게 된 상위 디렉터리 `dir6`, `dir5`도 차례로 지운다. |
| `rmdir dir5/dir6/dir7 dir5/dir6 dir5` | 위와 같은 결과를 하위부터 직접 지정하여 얻는다. |

- ★ `rmdir`은 **비어 있는 디렉터리만** 삭제한다. 내용이 있는 디렉터리는 `rm -r`로 삭제한다.

---

## 4. 파일 내용 출력: `cat`, `more`, `less`

| 명령 | 의미 |
|---|---|
| `cat [옵션] 파일` | 파일 내용을 **연속으로** 출력한다. `-n`은 행 번호를 붙인다. |
| `more [옵션] 파일` | 파일 내용을 **화면 단위로** 출력한다. `-10`처럼 한 번에 출력할 행 수를 지정할 수 있다. |
| `less 파일` | `more`를 개선하여 **앞뒤로 이동**하면서 화면 단위로 출력한다. |

```text
oss@Ubuntu:~$ cat /etc/hosts
oss@Ubuntu:~$ cat -n /etc/hosts
oss@Ubuntu:~$ more /etc/services
oss@Ubuntu:~$ more -10 /etc/services
oss@Ubuntu:~$ less /etc/services
```

| 명령 | 화면 이동 키 |
|---|---|
| `more` | `Space`: 다음 화면, `Enter`: 한 줄씩 스크롤, `q`: 종료 |
| `less` | `j`: 한 줄 다음, `k`: 한 줄 이전, `Space`/`Ctrl+f`: 다음 화면, `Ctrl+b`: 이전 화면, `q`: 종료 |

---

## 5. 파일 앞부분 · 뒷부분 출력: `head`, `tail`

| 명령 | 의미 |
|---|---|
| `head 파일` | 파일의 앞부분(기본 10행)을 출력한다. |
| `head -7 파일` | 지정한 행 수만큼 앞부분을 출력한다. |
| `tail 파일` | 파일의 뒷부분(기본 10행)을 출력한다. |
| `tail -7 파일` | 지정한 행 수만큼 뒷부분을 출력한다. |
| `tail -f 파일` | 파일 끝을 계속 지켜보며 새로 추가되는 행을 출력한다. |

- `tail -f`는 파일에 지속적으로 행이 추가되는 **로그 파일을 모니터링**할 때 유용하다. `Ctrl+C`로 끝낸다.

---

## 6. 파일 복사: `cp`

```text
cp [옵션] 파일1(디렉터리1) 파일2(디렉터리2)
```

| 명령 | 결과 |
|---|---|
| `cp /etc/hosts text1` | `/etc/hosts`를 현재 디렉터리에 `text1`이라는 이름으로 복사한다. |
| `cp text1 dir1` | 대상이 디렉터리이면 그 안에 **같은 이름**으로 복사한다(`dir1/text1`). |
| `cp text1 dir1/text2` | `dir1` 안에 `text2`라는 이름으로 복사한다. |
| `cp text1 /etc` | 일반 사용자는 `/etc`에 쓸 권한이 없어 실패한다(permission denied). |
| `cp /etc/hosts /etc/services temp` | 원본이 여러 개이면 마지막 인자는 **디렉터리여야** 한다. `temp`가 디렉터리가 아니면 실패한다. |
| `cp -i /etc/hosts text1` | `-i`(interactive): 대상 파일이 있으면 덮어쓸지 확인한다. |
| `cp dir1 dir2` | 디렉터리는 그냥 복사할 수 없다(copy directory failed). |
| `cp -r dir1 dir2` | `-r`(recursive): 디렉터리와 그 안의 내용을 모두 복사한다. |


### 헷갈리기 쉬운 점: 무엇이 원본이고 무엇이 대상인가

`cp [옵션] 파일1(디렉터리1) 파일2(디렉터리2)`의 괄호는 **그 자리에 파일이 올 수도, 디렉터리가 올 수도 있다**는 뜻이다. 결과는 두 가지로 정해진다.

1. **순서**: 항상 **왼쪽이 원본, 맨 오른쪽(마지막 인자)이 대상**이다. "copy A to B"로 읽는다. `cp` · `mv` 모두 같다.
2. **대상이 이미 있는 디렉터리인가?**
   - 그렇다 → 원본을 그 **안에** 원래 이름 그대로 넣는다.
   - 아니다 → 대상 이름으로 **새로 만들거나 덮어쓴다**.

![cp의 네 가지 경우](images/cp-cases.svg)

| 원본 | 대상 | 필요한 옵션 | 결과 | 예 |
|---|---|---|---|---|
| 파일 1개 | 없는 이름 | - | 그 이름의 복사본을 만든다 | `cp text1 text2` |
| 파일 1개 | 있는 파일 | - | **묻지 않고 덮어쓴다** (`-i`면 확인) | `cp text1 text2` |
| 파일 1개 | 있는 디렉터리 | - | 디렉터리 안에 같은 이름으로 | `cp text1 dir1` → `dir1/text1` |
| 파일 여러 개 | 있는 디렉터리 | - | 각각 원래 이름으로 그 안에 | `cp f1 f2 dir1` |
| 파일 여러 개 | 파일 또는 없는 이름 | - | **오류** (`target … is not a directory`) | `cp f1 f2 f3` |
| 디렉터리 | (무엇이든) | **`-r` 필수** | `-r`이 없으면 오류 (`omitting directory`) | `cp dir1 dir2` ❌ |
| 디렉터리 | 없는 이름 | `-r` | 그 이름으로 **통째로 복제** | `cp -r dir1 dir2` → `dir2/…` |
| 디렉터리 | 있는 디렉터리 | `-r` | 그 **안에** 들어간다 | `cp -r dir1 dir2` → `dir2/dir1/…` |
| 디렉터리 | 있는 파일 | `-r` | 오류 (디렉터리로 파일을 덮어쓸 수 없다) | |

- **원본이 여러 개이면 대상이 왜 디렉터리여야 하나?** 파일 하나에는 여러 파일을 담을 수 없기 때문이다. `cp A B C`에서 `C`가 파일이라면 A로 덮어쓰고 곧바로 B로 다시 덮어쓰게 되어 의미가 없다. 그래서 여러 원본은 원래 이름을 유지한 채 담아 둘 **디렉터리**가 필요하다.
- **같은 `cp -r dir1 dir2`의 결과가 두 가지인 이유**: `dir2`가 없으면 `dir2`가 `dir1`의 복사본이 되고, 이미 있으면 `dir2/dir1`이 생긴다. 같은 명령을 두 번 실행하면 두 번째에는 `dir2/dir1`이 생기므로 주의한다.
- `-r`이 필요한 이유: 디렉터리 안에는 파일과 하위 디렉터리가 계속 들어 있을 수 있다. 그 안까지 **재귀적으로(recursive)** 하나하나 복사하라는 뜻이다.

---

## 7. 파일 이동과 이름 변경: `mv`

```text
mv [옵션] 파일1(디렉터리1) 파일2(디렉터리2)
```

| 명령 | 결과 |
|---|---|
| `mv text1 data1` | 같은 디렉터리 안에서 옮기면 **이름 변경**이 된다. |
| `mv data1 dir1` | 대상이 디렉터리이면 그 안으로 **이동**한다. |
| `mv text1 dir1/data2` | 이동하면서 이름도 바꾼다. |
| `mv dir1/data1 dir1/data2 .` | 여러 파일을 현재 디렉터리(`.`)로 이동한다. |
| `mv -i data1 data2` | 대상 파일이 있으면 덮어쓸지 확인한다. |
| `mv dir2 dir3` | 디렉터리 이름을 바꾼다(`cp`와 달리 `-r`이 필요 없다). |


### 헷갈리기 쉬운 점: 이름 변경인가, 이동인가

`mv`도 `cp`와 같이 **왼쪽(원본) → 오른쪽(대상)** 으로 읽는다. 이름 변경이 될지 이동이 될지는 **대상이 실제로 무엇인지**로 결정된다.

![mv A B의 판단 순서](images/mv-decision.svg)

- `mv text1 data1`: `data1`이 없으므로 `text1`의 이름이 `data1`로 바뀐다.
- `mv data1 dir1`: `dir1`이 있는 디렉터리이므로 `dir1/data1`로 이동한다. 만약 `dir1`을 오타로 `dri1`이라고 쓰면 오류 없이 **이름이 `dri1`로 바뀌어 버린다**. `mv data1 dir1/`처럼 `/`를 붙이면 디렉터리가 없을 때 오류가 나서 이 실수를 막을 수 있다.
- `mv dir1/data1 dir1/data2 .`: 원본이 두 개이므로 마지막 인자 `.`(현재 디렉터리)로 둘 다 옮긴다.

**이름만 보고는 파일인지 디렉터리인지 알 수 없다.** 리눅스는 확장자로 종류를 정하지 않으므로 `text1`이 디렉터리일 수도 있다. 명령은 이름이 아니라 **디스크에 실제로 있는 것의 종류**를 보고 동작한다. 사람이 확인할 때는 다음을 쓴다.

| 명령 | 디렉터리 표시 | 예 |
|---|---|---|
| `ls -F` | 이름 뒤에 `/` | `dir1/`, `text1` (실행 파일은 `*`, 심볼릭 링크는 `@`) |
| `ls -l` | 맨 앞 글자가 `d` | `drwxr-xr-x … dir1`, `-rw-r--r-- … text1` ([2절 그림](#파일-상세-정보ls--l의-의미)) |
| `file 이름` | `directory`라고 출력 | `dir1: directory` |

**`mv`는 디렉터리를 옮길 때 `-r`이 필요 없는데 `cp`는 왜 필요한가?** 같은 파일 시스템 안에서 `mv`는 데이터를 건드리지 않고 **디렉터리 목록의 항목(이름 → inode 번호)만 옮긴다**. 디렉터리 하나를 옮기면 그 아래 내용은 저절로 따라온다. `cp`는 새 inode를 만들어 내용을 하나하나 **복사**해야 하므로 안의 내용까지 복사하라는 `-r`이 필요하다([inode](4-1-linux-files.md#5-linux-파일-시스템의-파일-구조)).

![mv는 목록의 항목만 옮기고, cp는 새 inode에 내용을 복사한다](images/mv-vs-cp-inode.svg)

- 다른 파일 시스템(예: USB로 마운트한 디렉터리)으로 `mv`하면 목록만 옮길 수 없으므로, 실제로는 복사한 뒤 원본을 삭제한다.

---

## 8. 파일 삭제: `rm`

```text
rm [옵션] 파일(디렉터리)
```

| 명령 | 결과 |
|---|---|
| `rm data2` | 파일을 삭제한다. |
| `rm -i data1` | 삭제할지 확인한다(confirm removal). |
| `rm dir4` | 디렉터리는 그냥 삭제할 수 없다(remove directory fail). |
| `rm -r dir4` | 디렉터리와 그 안의 내용을 모두 삭제한다. |
| `rm -ri dir4` | 디렉터리 안의 항목마다 삭제할지 확인하면서 삭제한다. |

- ⚠ **주의**: 리눅스에는 휴지통이 없으므로 `rm`으로 지운 파일은 복구하기 어렵다. `rm -r`은 특히 조심해서 쓴다.

---

## 9. 파일 링크 생성: `ln`

```text
ln [옵션] 원본파일 링크파일
```

| 명령 | 결과 |
|---|---|
| `ln dir1/text1 dir1/text1.ln` | **하드 링크**를 만든다. 원본과 **같은 inode 번호**를 가진다. |
| `ln -s dir1/text1 dir1/text1.sl` | `-s`: **심볼릭 링크**를 만든다. |

```text
oss@Ubuntu:~$ ln dir1/text1 dir1/text1.ln
oss@Ubuntu:~$ ls -i dir1                      ← 같은 inode 번호 확인
302005 text1  302005 text1.ln  302006 text2
oss@Ubuntu:~$ cat dir1/text1
oss@Ubuntu:~$ cat dir1/text1.ln               ← 내용까지 같은 것 확인
oss@Ubuntu:~$ ln -s dir1/text1 dir1/text1.sl
oss@Ubuntu:~$ ls -l dir1                      ← 심볼릭 링크 확인
-rw-r--r-- 2 oss oss 221  9월 20 15:15 text1
-rw-r--r-- 2 oss oss 221  9월 20 15:15 text1.ln
lrwxrwxrwx 1 oss oss  10  9월 20 15:30 text1.sl -> dir1/text1
-rw-r--r-- 1 oss oss 221  9월 20 15:15 text2
```

### 하드 링크와 심볼릭 링크의 차이

- inode는 [4-1](4-1-linux-files.md#5-linux-파일-시스템의-파일-구조)에서 "파일 = 파일명 + inode + 데이터 블록"으로 배운 구조체이다. 하드 링크는 파일명만 하나 더 붙이고 같은 inode를 쓰기 때문에 inode 번호가 같다.

![하드 링크는 같은 inode를 공유하고, 심볼릭 링크는 원본 경로를 내용으로 가진 별개의 파일이다](images/hard-vs-symbolic-link.svg)


| 구분 | 하드 링크 | 심볼릭 링크 |
|---|---|---|
| 만드는 방법 | `ln 원본 링크` | `ln -s 원본 링크` |
| 파일 종류 표시 | 원본과 같다(`-`) | **`l`**(소문자 L) |
| inode 번호 | 원본과 **같다**(같은 파일에 이름을 하나 더 붙인 것) | 원본과 **다르다**(별개의 파일) |
| 링크 수 | 하드 링크를 만들면 링크 수가 **증가**한다(위 예에서 1 → 2). | 원본의 링크 수가 증가하지 않는다. |
| 파일 내용 | 원본과 같은 데이터 블록을 가리킨다. | **원본 파일의 경로**를 내용으로 가진다. |
| 표시 | - | 파일명 뒤에 원본 파일명이 표시된다(`-> dir1/text1`). |
| 원본을 삭제하면 | 남은 이름으로 내용에 계속 접근할 수 있다. | 원본이 없어서 **연결할 수 없다**. |

---

## 10. 빈 파일 생성과 수정 시간 변경: `touch`

```text
touch [옵션] 파일
```

- 파일이 없으면 **빈 파일을 만들고**, 파일이 있으면 **수정 시간을 현재 시각으로** 바꾼다.
- `-t [[CC]YY]MMDDhhmm`: 수정 시간을 지정한 시각으로 바꾼다.

```text
oss@Ubuntu:~$ ls -l dir1/text1
-rw-r--r-- 2 oss oss 221  9월 20 15:15 dir1/text1
oss@Ubuntu:~$ touch dir1/text1
oss@Ubuntu:~$ ls -l dir1/text1
-rw-r--r-- 2 oss oss 221  9월 20 16:12 dir1/text1      ← 현재 시각으로 바뀜
oss@Ubuntu:~$ touch -t 12310101 dir1/text1             ← 12월 31일 01:01로 변경
oss@Ubuntu:~$ ls -l dir1/text1
-rw-r--r-- 2 oss oss 221 12월 31  2026 dir1/text1
```

---

## 11. 파일 내용 검색: `grep`

```text
grep [옵션] 패턴 파일
```

- `grep`은 global regular expression print의 약자로, 파일에서 **패턴이 포함된 행**을 찾아 출력한다.

| 명령 | 결과 |
|---|---|
| `grep root /etc/passwd` | `/etc/passwd`에서 `root`가 들어 있는 행을 출력한다. |
| `grep HTTP svc.txt` | 패턴이 포함된 행을 출력한다. |
| `grep -l HTTP *.txt` | `-l`: 패턴이 포함된 **파일 이름만** 표시한다. |
| `grep -n HTTP *.txt` | `-n`: **행 번호**를 포함하여 출력한다. |
| `grep -v grep` | `-v`: 패턴이 **없는** 행만 출력한다(과제 #3). |

---

## 12. 파일 찾기: `find`

```text
find [경로] [검색 조건] [동작]
```

| 명령 | 결과 |
|---|---|
| `find /bin/. -name ls` | `/bin` 아래에서 **이름**이 `ls`인 파일을 찾는다. |
| `find /home -user root` | `/home` 아래에서 **사용자 root가 소유한** 모든 파일을 찾는다. |
| `find /tmp -user root -exec rm {} \;` | 찾은 파일마다 `rm`을 **확인 없이** 실행한다. |
| `find /tmp -user root -ok rm {} \;` | 찾은 파일마다 `rm`을 실행할지 **확인하면서** 실행한다. |
| `find . -type f` | 종류(`-type`)가 일반 파일(`f`)인 것만 찾는다. (`d`는 디렉터리) |
| `find . -type f -size +5M` | 크기(`-size`)가 5 MB보다 큰 파일을 찾는다. |

- `-exec 명령 {} \;`에서 `{}`는 찾은 파일 이름으로 바뀌고, `\;`는 명령의 끝을 뜻한다.

![find는 파일을, grep은 파일 안의 행을 찾는다](images/find-vs-grep.svg)

| 구분 | `find` | `grep` |
|---|---|---|
| 찾는 대상 | **파일 자체** (이름, 소유자, 크기, 종류, 시간) | **파일 안의 내용** (패턴이 든 행) |
| 출력 | 파일 경로 목록 | 패턴이 든 행 (`-l`이면 파일 이름만) |
| 시작점 | 지정한 디렉터리부터 하위까지 모두 | 지정한 파일 (`-r`을 주면 디렉터리 아래 전부) |
| 예 | `find /home -name "*.txt"` | `grep root /etc/passwd` |

- "이름이 `*.conf`인 파일을 찾아라" → `find`, "`root`라는 글자가 들어 있는 줄을 찾아라" → `grep`
- 함께 쓰면 "`.txt` 파일 중에서 `TODO`가 들어 있는 파일"처럼 찾을 수 있다: `find . -name "*.txt" -exec grep -l TODO {} \;`
- `find`의 `-name "*.txt"`는 따옴표로 감싼다. 감싸지 않으면 쉘이 `*.txt`를 현재 디렉터리의 파일 이름들로 먼저 바꿔 버린다.

---

## 13. 명령 위치 찾기: `whereis`, `which`

| 명령 | 검색 위치 | 예 |
|---|---|---|
| `whereis [옵션] 파일` | `/bin`, `/usr/bin`, `/etc`, `/usr/etc`, `/sbin`, `/usr/sbin`, `/usr/share/man` 등 **정해진 디렉터리**에서만 검색한다. 실행 파일, 소스, 매뉴얼 파일의 위치를 함께 보여 준다. | `whereis mv`<br>`whereis ls grep find firefox` |
| `which 명령` | **PATH 환경 변수**로 지정된 경로에서 실행 파일을 검색한다. | `which mv`<br>`which ls grep find firefox` |


### 헷갈리기 쉬운 점: "명령 위치"란 무엇인가

`ls`, `cp`, `mv` 같은 명령은 대부분 디스크 어딘가에 저장된 **실행 파일(프로그램)** 이다. **명령 위치**는 그 실행 파일이 **어느 디렉터리에 저장되어 있는지**를 뜻한다. Windows에서 바탕화면 아이콘을 눌러도 실제 프로그램은 `C:\Program Files\…\chrome.exe`에 있는 것과 같다.

- 터미널에 `ls`라고 치는 것과 `/usr/bin/ls`라고 전체 경로를 치는 것은 **같은 프로그램**을 실행한다.
- 경로 없이 이름만 쳐도 실행되는 것은 **`PATH` 환경 변수**([8-2 주요 환경 변수](../week08-shell-vi-editor/8-2-shell-environment.md#주요-환경-변수)) 덕분이다. 쉘은 `PATH`에 적힌 디렉터리들을 **왼쪽부터 차례로** 뒤져서 처음 찾은 실행 파일을 실행한다.

  ```text
  oss@Ubuntu:~$ echo $PATH
  /usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin:…
  ```

![명령을 입력하면 쉘이 PATH에서 실행 파일을 찾는 과정](images/command-path-search.svg)

| 명령 | 찾는 곳 | 보여 주는 것 | 예 |
|---|---|---|---|
| `which 명령` | `PATH`의 디렉터리 | **실제로 실행될** 실행 파일 하나 | `which ls` → `/usr/bin/ls` |
| `whereis 명령` | 정해진 시스템 디렉터리(`/bin`, `/usr/bin`, `/usr/share/man` 등) | 실행 파일 + **매뉴얼 · 소스** 위치 | `whereis ls` → `ls: /usr/bin/ls /usr/share/man/man1/ls.1.gz` |
| `type 명령` | 쉘 자신 + `PATH` | 명령의 **종류**(alias · 내장 · 파일) | `type cd` → `cd is a shell builtin` |

- **`which cd`는 아무것도 출력하지 않는다.** `cd`는 실행 파일이 아니라 쉘에 들어 있는 **내장 명령**이기 때문이다. 이런 명령은 `type`으로 확인한다([8-1 `type`](../week08-shell-vi-editor/8-1-shell-overview.md#33-쉘-명령의-종류-확인-type)).
- 명령 위치를 확인하는 경우
  - 같은 프로그램이 여러 버전 설치되어 있을 때 어느 것이 실행되는지 볼 때 (예: `which python3`)
  - 설치되어 있는지 확인할 때: `which firefox`가 아무것도 출력하지 않으면 설치되지 않았거나 `PATH`에 없는 것이다.
- **현재 디렉터리는 `PATH`에 없다.** 그래서 내가 만든 스크립트는 `hello.sh`가 아니라 `./hello.sh`처럼 위치를 붙여 실행한다([10-1 스크립트 실행](../week10-shell-scripting/10-1-shell-script-basics.md#2-쉘-스크립트-파일-생성-절차)).

---

## 연습문제

**01.** 다음 일을 하는 명령을 쓰시오.

1. 현재 작업 디렉터리의 절대 경로를 출력한다.
2. 어디에 있든 홈 디렉터리로 이동한다.
3. 루트 디렉터리의 모든 파일을 숨김 파일과 종류 기호(`/`, `@`, `*`)를 붙여 나열한다.
4. `/etc` 디렉터리 **자체**의 상세 정보를 출력한다(그 안의 파일 목록이 아니라).
5. 현재 디렉터리 아래의 하위 디렉터리까지 모두 나열한다.

<details><summary>풀이</summary>

1. `pwd`
2. `cd`
3. `ls -aF /`
4. `ls -ld /etc`
5. `ls -R`

</details>

**02.** 다음 명령을 차례로 실행할 때 실패하는 명령을 고르고, 실패하지 않게 고치시오.

```bash
$ mkdir dir5/dir6/dir7
$ rmdir dir5
```

<details><summary>풀이</summary>

- `mkdir dir5/dir6/dir7`: 중간 디렉터리 `dir5`, `dir6`이 없으므로 실패한다. → `mkdir -p dir5/dir6/dir7`
- `rmdir dir5`: `dir5`가 비어 있지 않으므로 실패한다. → `rmdir -p dir5/dir6/dir7` 또는 `rm -r dir5`

</details>

**03.** 다음 상황에 알맞은 명령을 쓰시오.

1. `/etc/services`처럼 긴 파일을 앞뒤로 이동하면서 읽고 싶다.
2. `/etc/hosts`의 내용을 행 번호를 붙여 출력하고 싶다.
3. 계속 줄이 추가되는 로그 파일 `/var/log/syslog`를 실시간으로 지켜보고 싶다.
4. `/etc/passwd`의 마지막 5행만 보고 싶다.

<details><summary>풀이</summary>

1. `less /etc/services`
2. `cat -n /etc/hosts`
3. `tail -f /var/log/syslog` (`Ctrl+C`로 끝낸다)
4. `tail -5 /etc/passwd`

</details>

**04.** 현재 디렉터리에 파일 `text1`과 디렉터리 `dir1`, `dir2`가 있다. 다음 명령의 결과를 쓰시오.

1. `cp text1 dir1`
2. `cp text1 dir1/text2`
3. `cp dir1 dir3`
4. `cp -r dir1 dir3`
5. `mv text1 data1`
6. `mv dir2 dir4`

<details><summary>풀이</summary>

1. `dir1` 안에 같은 이름 `text1`으로 복사된다(`dir1/text1`).
2. `dir1` 안에 `text2`라는 이름으로 복사된다.
3. 디렉터리는 그냥 복사할 수 없어 **실패**한다.
4. `dir1`과 그 안의 내용 전체가 `dir3`으로 복사된다.
5. 같은 디렉터리 안에서 옮기므로 `text1`의 이름이 `data1`로 바뀐다.
6. 디렉터리 이름이 `dir4`로 바뀐다(`mv`는 `-r`이 필요 없다).

</details>

**05.** 내용이 있는 디렉터리 `old`를 지우려고 한다. 항목마다 지울지 확인하면서 지우는 명령을 쓰시오. 또 리눅스에서 `rm`을 조심해서 써야 하는 이유를 쓰시오.

<details><summary>풀이</summary>

- `rm -ri old`
- 리눅스에는 휴지통이 없어 `rm`으로 지운 파일은 복구하기 어렵다.

</details>

**06.** 다음 명령을 실행한 뒤 `ls -il`을 실행하였다. 물음에 답하시오.

```bash
$ ln data data.ln
$ ln -s data data.sl
```

1. `data`와 inode 번호가 같은 파일은?
2. `data`의 링크 수는 몇이 되는가? (처음에는 1)
3. 파일 종류가 `l`로 표시되는 파일은?
4. `rm data`를 실행한 뒤 `cat data.ln`과 `cat data.sl`의 결과는 각각 어떻게 되는가?

<details><summary>풀이</summary>

1. `data.ln` (하드 링크는 같은 inode를 쓴다)
2. **2** (하드 링크를 만들면 링크 수가 늘고, 심볼릭 링크는 늘리지 않는다)
3. `data.sl` (`data.sl -> data`로 표시된다)
4. `cat data.ln`은 **원래 내용이 그대로 출력**된다. `cat data.sl`은 가리키던 경로 `data`가 없으므로 **파일이 없다는 오류**가 난다.

</details>

**07.** `touch` 명령이 하는 두 가지 일을 쓰고, `memo.txt`의 수정 시간을 12월 25일 18시 30분으로 바꾸는 명령을 쓰시오.

<details><summary>풀이</summary>

- 파일이 없으면 **빈 파일을 만들고**, 있으면 **수정 시간을 현재 시각으로** 바꾼다.
- `touch -t 12251830 memo.txt`

</details>

**08.** 다음 일을 하는 명령을 쓰시오.

1. `/etc/passwd`에서 `oss`가 들어 있는 행을 행 번호와 함께 출력한다.
2. 현재 디렉터리의 `.txt` 파일 중 `HTTP`가 들어 있는 **파일 이름만** 출력한다.
3. `ps -ef` 결과에서 `grep`이 들어 있지 않은 행만 출력한다.

<details><summary>풀이</summary>

1. `grep -n oss /etc/passwd`
2. `grep -l HTTP *.txt`
3. `ps -ef | grep -v grep`

</details>

**09.** 다음 일을 하는 `find` 명령을 쓰시오.

1. `/bin` 아래에서 이름이 `ls`인 파일을 찾는다.
2. `/home` 아래에서 `root`가 소유한 파일을 찾는다.
3. 현재 디렉터리 아래에서 크기가 5 MB보다 큰 일반 파일을 찾는다.
4. `/tmp` 아래에서 `root`가 소유한 파일을 찾아 하나씩 확인하면서 삭제한다.

<details><summary>풀이</summary>

1. `find /bin -name ls`
2. `find /home -user root`
3. `find . -type f -size +5M`
4. `find /tmp -user root -ok rm {} \;` (확인 없이 지우려면 `-ok` 대신 `-exec`)

</details>

**10.** `whereis ls`와 `which ls`의 차이를 검색 위치와 출력 내용으로 설명하시오.

<details><summary>풀이</summary>

- `whereis`: `/bin`, `/usr/bin`, `/usr/share/man` 등 **정해진 디렉터리**에서 찾고, 실행 파일 · 소스 · 매뉴얼 파일의 위치를 함께 보여 준다.
- `which`: **PATH 환경 변수**에 지정된 경로에서 찾고, 실제로 실행될 실행 파일의 경로만 보여 준다.

</details>

**11.** 현재 디렉터리에 `src` 디렉터리(안에 파일 `x`)만 있다. 다음 명령을 차례로 실행한 뒤 `x` 파일의 경로를 모두 쓰시오.

```text
cp src dst
cp -r src dst
cp -r src dst
```

<details><summary>풀이</summary>

- `cp src dst`: `-r`이 없어 실패한다(아무것도 생기지 않는다).
- 첫 번째 `cp -r src dst`: `dst`가 없으므로 `dst`가 `src`의 복사본이 된다 → `dst/x`
- 두 번째 `cp -r src dst`: `dst`가 이미 있는 디렉터리이므로 그 안으로 들어간다 → `dst/src/x`

최종: `src/x`, `dst/x`, `dst/src/x`

</details>

**12.** `dir1`이라는 디렉터리 안으로 `data1`을 옮기려다 `mv data1 dri1`로 오타를 냈다. 어떤 일이 생기는지 쓰고, 이런 실수를 막는 입력 습관을 쓰시오.

<details><summary>풀이</summary>

`dri1`이라는 디렉터리가 없으므로 오류 없이 `data1`의 **이름이 `dri1`로 바뀐다**. 디렉터리 안으로 옮길 때는 `mv data1 dir1/`처럼 끝에 `/`를 붙이면, 디렉터리가 없을 때 오류가 나서 실수를 바로 알 수 있다.

</details>

**13.** `cp`는 디렉터리를 복사할 때 `-r`이 필요한데 `mv`는 디렉터리를 옮길 때 `-r`이 필요 없는 이유를 inode와 관련지어 설명하시오.

<details><summary>풀이</summary>

같은 파일 시스템 안에서 `mv`는 데이터를 복사하지 않고 **디렉터리 목록의 항목(이름 → inode 번호)만 옮긴다**. 디렉터리 항목 하나를 옮기면 그 아래 내용은 그대로 따라온다. `cp`는 새 inode를 만들어 내용을 실제로 복사하므로, 하위 내용까지 재귀적으로 복사하라는 `-r`이 필요하다.

</details>

**14.** 파일 이름만 보고는 `text1`이 파일인지 디렉터리인지 알 수 없다. 확인하는 명령 두 가지와 각 출력에서 디렉터리를 알아보는 방법을 쓰시오.

<details><summary>풀이</summary>

- `ls -l`: 맨 앞 글자가 `d`이면 디렉터리(`drwxr-xr-x`), `-`이면 일반 파일
- `ls -F`: 디렉터리 이름 뒤에 `/`가 붙는다(`text1/`)

(`file text1`로도 확인할 수 있다.)

</details>

**15.** 다음 명령의 출력이 각각 어떻게 되는지 쓰고, `which cd`의 결과가 다른 이유를 쓰시오.

`which ls`, `which cd`, `type cd`

<details><summary>풀이</summary>

- `which ls` → `/usr/bin/ls` (PATH에서 찾은 실행 파일)
- `which cd` → 아무것도 출력하지 않는다
- `type cd` → `cd is a shell builtin`

`cd`는 디스크의 실행 파일이 아니라 쉘에 들어 있는 **내장 명령**이라 `PATH`에서 찾을 수 없다.

</details>

**16.** 홈 디렉터리 아래에서 이름이 `.conf`로 끝나는 파일을 찾는 명령과, `/etc/passwd`에서 `oss`가 들어 있는 줄을 찾는 명령을 쓰시오. 두 명령이 찾는 대상의 차이를 쓰시오.

<details><summary>풀이</summary>

- `find ~ -name "*.conf"`
- `grep oss /etc/passwd`

`find`는 이름 · 소유자 · 크기 같은 조건으로 **파일 자체**를 찾고, `grep`은 파일 **안의 내용**에서 패턴이 든 행을 찾는다.

</details>

---

[🏠 4주차 학습 가이드](README.md) · [◀ 4-1. LINUX 파일 개요](4-1-linux-files.md) · 다음: [4-3. 파일 속성 명령 ▶](4-3-file-attribute-commands.md)
