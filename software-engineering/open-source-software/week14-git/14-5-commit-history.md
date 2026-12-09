# 14-5. 커밋 히스토리 조회하기: `log`

[🏠 14주차 학습 가이드](README.md) · [◀ 14-4. 수정하고 저장소에 저장하기](14-4-recording-changes.md)

> 💡 Git 명령은 시험에 출제되지 않는다. 개념 학습용으로 정리한다.

---

## 1. 커밋 히스토리 조회: `git log`

- 저장소의 커밋 히스토리를 **시간순(최신 커밋이 먼저)** 으로 출력한다.

```text
oss@Ubuntu:~$ git clone https://github.com/schacon/simplegit-progit
oss@Ubuntu:~$ cd simplegit-progit
oss@Ubuntu:~/simplegit-progit$ git log
commit ca82a6dff817ec66f44342007202690a93763949 (HEAD -> master, origin/master, origin/HEAD)
Author: Scott Chacon <schacon@gmail.com>
Date:   Mon Mar 17 21:52:11 2008 -0700

    changed the verison number
...
commit a11bef06a3f659402fe7563abf99ad00de2209e6
Author: Scott Chacon <schacon@gmail.com>
Date:   Sat Mar 15 10:31:28 2008 -0700

    first commit
```

| 출력 항목 | 의미 |
|---|---|
| `commit ca82a6d...` | SHA-1 체크섬 |
| `Author:` | 저자 정보 (이름, 이메일) |
| `Date:` | 커밋 날짜 |
| 들여쓴 줄 | 커밋 메시지 |

---

## 2. 조회 옵션

### 2.1 diff · 개수 · 통계: `-p`, `-<개수>`, `--stat`

| 옵션 | 기능 |
|---|---|
| `-p` | 각 커밋의 diff 결과를 함께 출력 |
| `-<개수>` | 최근 몇 개의 결과만 출력 (예: `-2`) |
| `--stat` | 각 커밋의 통계(변경된 파일, 추가 · 삭제된 줄 수) 출력 |

```text
oss@Ubuntu:~/simplegit-progit$ git log -p -2
...
diff --git a/Rakefile b/Rakefile
--- a/Rakefile
+++ b/Rakefile
...
-    s.version   =   "0.1.0"
+    s.version   =   "0.1.1"
...
oss@Ubuntu:~/simplegit-progit$ git log --stat
...
 README           |  6 ++++++
 Rakefile         | 23 +++++++++++++++++++++++
 lib/simplegit.rb | 25 +++++++++++++++++++++++++
 3 files changed, 54 insertions(+)
```

- 통계에서 숫자는 그 파일에서 변경된 줄 수이고, `+`는 그 양을 나타내는 그래프이다.

### 2.2 출력 형식 선택: `--pretty`

| 옵션 | 출력 |
|---|---|
| `--pretty=oneline` | 각 커밋을 한 줄로 출력 |
| `--pretty=short`, `=full`, `=fuller` | 표시할 항목을 다양하게 선택 (뒤로 갈수록 자세함) |
| `--pretty=format:"형식"` | 출력 형식을 직접 지정 |

```text
oss@Ubuntu:~/simplegit-progit$ git log --pretty=oneline
ca82a6dff817ec66f44342007202690a93763949 (HEAD -> master, origin/master, origin/HEAD) changed the verison number
085bb3bcb608e1e8451d4b2432f8ecbe6306e7e7 removed unnecessary test code
a11bef06a3f659402fe7563abf99ad00de2209e6 first commit
```

### 2.3 출력 형식 지정: `--pretty=format`

- 출력 형식을 지정하므로, 결과를 다른 프로그램으로 파싱할 때 유용하다.

```text
oss@Ubuntu:~/simplegit-progit$ git log --pretty=format:"%h - %an, %ar : %s"
ca82a6d - Scott Chacon, 16년 전 : changed the verison number
085bb3b - Scott Chacon, 16년 전 : removed unnecessary test code
a11bef0 - Scott Chacon, 16년 전 : first commit
```

| 형식 | 설명 | 형식 | 설명 |
|---|---|---|---|
| `%H` | 커밋 해시 | `%ad` | 저자 시간 |
| `%h` | 짧은 길이 커밋 해시 | `%ar` | 저자 상대적 시간 |
| `%T` | 트리 해시 | `%cn` | 커미터 이름 |
| `%t` | 짧은 길이 트리 해시 | `%ce` | 커미터 이메일 |
| `%P` | 부모 해시 | `%cd` | 커미터 시간 |
| `%p` | 짧은 길이 부모 해시 | `%cr` | 커미터 상대적 시간 |
| `%an` | 저자 이름 | `%s` | 요약 (커밋 메시지 첫 줄) |
| `%ae` | 저자 메일 | | |

- 💡 **참고**: **저자**(author)는 원래 코드를 작성한 사람이고, **커미터**(committer)는 그 변경을 저장소에 커밋한 사람이다. 보통은 같지만, 다른 사람의 패치를 적용하면 달라진다.

### 2.4 그래프로 조회: `--graph`

- 브랜치와 머지 히스토리를 **ASCII 그래프**로 출력한다.

```text
oss@Ubuntu:~/libgit2$ git log --pretty=format:"%h %s" --graph
* 42825e4f5 commit test...
*   12832bab7 Merge pull request #6326 from libgit2/ethomson/url_parse
|\
| * 1ee9b1fb2 url: only allow @s in usernames for ssh urls
| * 373a3c9ab url_parse: introduce our own url parsing
| * ffef8e01d url: test that we don't expand % encoding in paths
| * fb6c86a24 url: remove invalid scp url parsing test
| * 96d2d4291 net: move url tests into util
* |   d0203b648 Merge pull request #6429 from csware/safe.directory-wildcard
|\ \
| * | 594bd70b8 Add support for "safe.directory *"
* | |   33e1c9853 Merge pull request #6413 from martinvonz/bsd-2-clause
|\ \ \
| * | | aa1605dd1 add 2-clause BSD license to COPYING
* | | |   8c7345e85 Merge pull request #6416 from slackner/httpclient_update_options
|\ \ \ \
| |_|/ /
```

---

## 3. 조회 범위 제한 (조건 검색)

```text
oss@Ubuntu:~/libgit2$ git log --pretty="%h - %s" --since="2008-10-01" --before="2008-11-01" --no-merges
3e89665eb - Scratch the git_revp_attr configuration of a git_revp
6dafd0566 - Document the return NULL style of calling convention
...
4181c23e - Mark git_oid parameters const when they shouldn't be modified
c15648cbd - Initial draft of libgit2
```

| 옵션 | 설명 |
|---|---|
| `-n` | 최근 n개의 커밋만 조회 |
| `--since`, `--after` | 명시한 날짜 이후의 커밋만 조회 |
| `--until`, `--before` | 명시한 날짜 이전의 커밋만 조회 |
| `--author` | 입력한 저자의 커밋만 조회 |
| `--committer` | 입력한 커미터의 커밋만 조회 |
| `--grep` | 커밋 메시지 안의 텍스트 검색 |
| `-S[검색어]` | 커밋 변경 내용 안의 텍스트 검색 |

- 위 예는 2008년 10월 한 달 동안의 커밋 중 머지 커밋을 제외(`--no-merges`)하고 출력한다.

---

[🏠 14주차 학습 가이드](README.md) · [◀ 14-4. 수정하고 저장소에 저장하기](14-4-recording-changes.md)
