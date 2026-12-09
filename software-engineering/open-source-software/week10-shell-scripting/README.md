# Week 10: LINUX 개발 환경 (2) — Shell 프로그래밍

[🏠 오픈소스소프트웨어](../README.md) · **10주차 학습 가이드** · 📑 [10-1](10-1-shell-script-basics.md) · [10-2](10-2-flow-control.md) · [10-3](10-3-debugging-functions.md)

[◀ 8-3. LINUX 텍스트 편집기 (vi)](../week08-shell-vi-editor/8-3-vi-editor.md) · 다음: [10-1. Shell 프로그래밍 기초 (스크립트, 변수, 표준 입력, 연산) ▶](10-1-shell-script-basics.md)

오픈소스소프트웨어 10주차 정리이다. 쉘 스크립트의 작성과 실행, 변수, 표준 입력, 정수 · 실수 연산, 조건문, 반복문, 패턴 검색, 디버깅, 함수를 다룬다.

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 10-1 | [Shell 프로그래밍 기초](10-1-shell-script-basics.md) | 쉘 스크립트와 쉘 프로그램, 작성 · 실행 절차, `#!` 구조, 변수, `read`, `expr`, `bc` |
| 10-2 | [흐름 제어](10-2-flow-control.md) | `if` · `elif` · `else`, 조건 연산자(`-gt` `-eq` ...), `for` · `while` · `until`, `case`, `select` |
| 10-3 | [디버깅과 함수](10-3-debugging-functions.md) | `bash -x`, `set -x` / `set +x`, 함수 정의와 호출, 매개변수, `return`과 `$?` |

## 핵심 정리

- **스크립트 실행**
  - 첫 줄 `#!/bin/bash`는 스크립트를 처리할 인터프리터를 지정한다.
  - `chmod 755`(또는 711)로 실행 권한을 주고 `./파일.sh`로 실행하거나, `bash 파일.sh`로 실행한다.
- **변수**
  - 선언 없이 `변수=값`으로 만든다. `=` 양쪽에 공백을 두지 않는다.
  - 사용할 때는 `$변수`로 쓰고, `read 변수`로 입력받는다.
- **연산**
  - 정수 연산은 ``c=`expr $a + $b` ``처럼 역따옴표로 감싸고, 연산자 양쪽에 공백을 둔다. 곱셈은 `\*`이다.
  - 실수 연산은 `bc`를 쓰고, 수학 함수는 `bc -l`, 소수점 자릿수는 `scale`로 정한다.
- **조건문**
  - `if [ 조건식 ]; then ... fi`이며, 대괄호 안쪽에 공백을 둔다.
  - 정수 비교는 `-gt` `-ge` `-eq` `-lt` `-le` `-ne`, 문자열 검사는 `-z`(비었음), `-n`(비지 않음)이다.
- **반복문**
  - `for`는 목록의 개수만큼 반복하며, `{1..5}`, `{1..10..2}`, `((i=0; i<5; i++))` 형식도 쓴다.
  - `while`은 조건이 참인 동안, `until`은 조건이 거짓인 동안 반복한다.
- **패턴 검색**
  - `case 변수 in 패턴) ...;; *) ...;; esac`로 분기한다.
  - `select`는 번호 메뉴를 만들며, `break`로 빠져나온다.
- **디버깅과 함수**
  - `bash -x`나 `#!/bin/bash -x`는 전체를, `set -x` · `set +x`는 일부 구간을 추적한다.
  - 함수 인자는 `$1`, `$2`로 받고, `return` 값(0\~255)은 `$?`로 확인한다.

## 과제 #6: LINUX Shell 프로그래밍

작성한 쉘 스크립트와 결과를 보여 주고 설명하는 과제 보고서(`이름_학번_06.odt`)를 제출한다. 과제 #3의 보고서 양식을 따른다.

### (1) `myadduser.sh`

새로운 사용자의 정보가 `/etc/passwd`에 `user99:x:9999:9999::/home/user99:/bin/bash`처럼 나타나도록 사용자를 생성하는 스크립트를 작성한다.

```text
oss@Ubuntu:~/sh$ ./myadduser.sh
==<사용자가 입력한 계정 생성 예제>==
생성할 계정: user99
UID: 9999
GID: 9999
홈디렉토리: user99
사용할 sh: bash
==<사용자가 입력한 계정 확인>==
user99:x:9999:9999::/home/user99:/bin/bash
==<사용자가 입력한 홈디렉토리 확인>==
합계 24
drwxr-x--- 21 oss    oss    4096 11월 17 15:39 oss
drwxr-x---  2 user4  user4  4096 11월  5 17:39 user4
drwxr-x---  2 user5  user5  4096 10월 23 22:45 user5
drwxr-x--- 14 user6  user5  4096 10월 20 23:05 user6
drwxr-x---  2 user99 user99 4096 11월 17 15:40 user99
```

- 계정이 만들어지면 로그인 화면에 `oss`, `user4`, `user5`, `user6`과 함께 `user99`가 나타난다.

💡 **참고 답안** (`sudo ./myadduser.sh`로 실행)

```bash
#!/bin/bash
echo "==<사용자가 입력한 계정 생성 예제>=="
echo -n "생성할 계정: "; read username
echo -n "UID: "; read uid
echo -n "GID: "; read gid
echo -n "홈디렉토리: "; read homedir
echo -n "사용할 sh: "; read shname

groupadd -g $gid $username                       # GID 9999인 그룹을 먼저 만든다
useradd -m -d /home/$homedir -u $uid -g $gid -s /bin/$shname $username

echo "==<사용자가 입력한 계정 확인>=="
grep ^$username: /etc/passwd
echo "==<사용자가 입력한 홈디렉토리 확인>=="
ls -l /home
```

- `useradd -g`에는 이미 있는 그룹을 지정해야 하므로 `groupadd -g 9999`로 그룹을 먼저 만든다.
- `-m`은 홈 디렉터리를 만들고, `-d`, `-u`, `-g`, `-s`는 각각 홈 디렉터리, UID, GID, 로그인 쉘을 지정한다. → [6주차 `useradd`](../week06-user-filesystem-commands/6-2-user-group-commands.md#11-계정-생성-useradd)

### (2) `calcdate.sh`

현재 월에서 이전 월과 다음 월, 현재 연도에서 다음 연도를 구하여 출력하는 스크립트를 작성한다.

- 메뉴 방식으로 사용자가 선택하게 한다: 1. 현재년도, 2. 다음년도, 3. 이전월, 4. 현재월, 5. 다다음월, 6. 종료
- 현재 월은 `date +%m`, 현재 연도는 `date +%Y`로 얻는다.

```text
oss@Ubuntu:~/sh$ ./calcdate.sh
메뉴를 선택하세요:
1) 현재년도
2) 다음년도
3) 이전월
4) 현재월
5) 다다음월
6) 종료
#? 5
01
#? 3
10
#? 2
2027
#? 6
```

💡 **참고 답안**

```bash
#!/bin/bash
month=`date +%m`                  # 현재 월 (01~12)
year=`date +%Y`                   # 현재 연도
m=`expr $month + 0`               # 앞의 0을 떼어 정수로 (09 → 9)

echo "메뉴를 선택하세요: "
select menu in 현재년도 다음년도 이전월 현재월 다다음월 종료
do
    case $menu in
        현재년도) echo $year;;
        다음년도) echo `expr $year + 1`;;
        이전월)
            prev=`expr $m - 1`
            if [ $prev -eq 0 ]; then prev=12; fi
            printf "%02d\n" $prev;;
        현재월) printf "%02d\n" $m;;
        다다음월)
            next=`expr $m + 2`
            if [ $next -gt 12 ]; then next=`expr $next - 12`; fi
            printf "%02d\n" $next;;
        종료) break;;
        *) echo "invalid..";;
    esac
done
```

- 1월의 이전 달은 12월, 11 · 12월의 다다음 달은 다음 해 1 · 2월이 되도록 12를 기준으로 보정한다.
- `printf "%02d"`는 한 자리 수 앞에 0을 붙여 `01`처럼 두 자리로 출력한다.

---

[🏠 오픈소스소프트웨어](../README.md) · **10주차 학습 가이드** · 📑 [10-1](10-1-shell-script-basics.md) · [10-2](10-2-flow-control.md) · [10-3](10-3-debugging-functions.md)

[◀ 8-3. LINUX 텍스트 편집기 (vi)](../week08-shell-vi-editor/8-3-vi-editor.md) · 다음: [10-1. Shell 프로그래밍 기초 (스크립트, 변수, 표준 입력, 연산) ▶](10-1-shell-script-basics.md)
