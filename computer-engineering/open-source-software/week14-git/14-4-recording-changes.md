# 14-4. 수정하고 저장소에 저장하기

[🏠 14주차 학습 가이드](README.md) · [◀ 14-3. Git 설치 · 설정과 저장소 만들기](14-3-git-setup-repository.md) · 다음: [14-5. 커밋 히스토리 조회하기 ▶](14-5-commit-history.md)

> 💡 Git 명령은 시험에 출제되지 않는다. 개념 학습용으로 정리한다.

---

## 1. 파일의 상태 확인: `status`

### 1.1 Clone한 저장소의 상태

```text
oss@Ubuntu:~$ git status
fatal: (현재 폴더 또는 상위 폴더 중 일부가) 깃 저장소가 아닙니다: .git
oss@Ubuntu:~$ cd libgit2/
oss@Ubuntu:~/libgit2$ git status
현재 브랜치 main
브랜치가 'origin/main'에 맞게 업데이트된 상태입니다.
커밋할 사항 없음, 작업 폴더 깨끗함
```

- 저장소가 아닌 곳에서 실행하면 오류가 난다.
- clone 직후에는 모든 파일이 Tracked이면서 Unmodified이므로 "작업 폴더 깨끗함"이 출력된다.

### 1.2 새로운 파일 생성: Untracked

```text
oss@Ubuntu:~/libgit2$ echo 'My Project' > README
oss@Ubuntu:~/libgit2$ git status
현재 브랜치 main
브랜치가 'origin/main'에 맞게 업데이트된 상태입니다.
추적하지 않는 파일:
  (커밋할 사항에 포함하려면 "git add <파일>..."을 사용하십시오)
	README
커밋할 사항을 추가하지 않았지만 추적하지 않는 파일이 있습니다 (추적하려면 "git add"를 사용하십시오)
```

- 새로 만든 `README`는 **"추적하지 않는 파일"**, 즉 **Untracked** 상태이다.

### 1.3 파일을 추적(Tracked)하기: `add`

```text
oss@Ubuntu:~/libgit2$ git add README
oss@Ubuntu:~/libgit2$ git status
현재 브랜치 main
브랜치가 'origin/main'에 맞게 업데이트된 상태입니다.
커밋할 변경 사항:
  (스테이지에서 제외하려면 "git restore --staged <file>..."을 사용하시오)
	새 파일:       README
```

- **"커밋할 변경 사항"** 에 들어 있는 파일은 **Staged** 상태이다.

---

## 2. Modified 상태의 파일을 Staged 상태로 변경하기

### 2.1 Tracked 파일 수정: Modified

```text
oss@Ubuntu:~/libgit2$ vi AUTHORS
... 저자 목록 끝에 본인의 영문 이름을 기록한 후 저장(:wq)
oss@Ubuntu:~/libgit2$ git status
현재 브랜치 main
브랜치가 'origin/main'에 맞게 업데이트된 상태입니다.
커밋할 변경 사항:
  (스테이지에서 제외하려면 "git restore --staged <file>..."을 사용하시오)
	새 파일:       README
커밋하도록 정하지 않은 변경 사항:
  (무엇을 커밋할지 바꾸려면 "git add <파일>..."을 사용하십시오)
  (use "git restore <file>..." to discard changes in working directory)
	수정함:        AUTHORS
```

- **"커밋하도록 정하지 않은 변경 사항"** 에 들어 있는 파일은 **Modified** 상태이다.

### 2.2 Modified 파일을 Stage하기

```text
oss@Ubuntu:~/libgit2$ git add AUTHORS
oss@Ubuntu:~/libgit2$ git status
...
커밋할 변경 사항:
  (스테이지에서 제외하려면 "git restore --staged <file>..."을 사용하시오)
	수정함:        AUTHORS
	새 파일:       README
```

- `git add`는 새 파일을 추적할 때뿐 아니라 **수정한 파일을 Staged 상태로 만들 때**도 쓴다.

### 2.3 Stage한 뒤 다시 수정하면: Staged이면서 Modified

```text
oss@Ubuntu:~/libgit2$ vi AUTHORS
... 저자 목록 끝에 친구의 영문 이름을 기록한 후 저장(:wq)
oss@Ubuntu:~/libgit2$ git status
...
커밋할 변경 사항:
	수정함:        AUTHORS
	새 파일:       README
커밋하도록 정하지 않은 변경 사항:
  (무엇을 커밋할지 바꾸려면 "git add <파일>..."을 사용하십시오)
  (작업 디렉토리의 변경을 무시하려면 "git restore <file>..."을 사용하시오)
	수정함:        AUTHORS
```

- `AUTHORS` 파일이 **Staged와 Modified 두 상태에 동시에** 놓인다.
- Staging Area에는 `git add`를 실행한 시점의 내용(본인 이름까지)이 있고, 그 이후의 수정(친구 이름)은 아직 Modified 상태이다. 지금 커밋하면 `git add` 시점의 내용만 커밋된다.

### 2.4 다시 Stage하고 짧게 확인하기: `status -s`

```text
oss@Ubuntu:~/libgit2$ git add AUTHORS
oss@Ubuntu:~/libgit2$ git status
...
커밋할 변경 사항:
	수정함:        AUTHORS
	새 파일:       README
oss@Ubuntu:~/libgit2$ git status -s
M  AUTHORS
A  README
```

| 표시 | 의미 |
|---|---|
| `M` | 수정한 파일 (Modified) |
| `A` | 추가한 파일 (Added) |
| `??` | 아직 추적하지 않은 새 파일 (Untracked) |

- 💡 **참고**: `-s`(short) 출력에서 왼쪽 칸은 Staging Area의 상태, 오른쪽 칸은 워킹 디렉터리의 상태를 나타낸다. 2.3처럼 Stage 후 다시 수정한 파일은 `MM`으로 표시된다.

---

## 3. 관리 대상에서 제외하기: `.gitignore`

- 로그 파일이나 빌드하면서 임시로 생성된 파일들은 관리 대상에서 제외할 필요가 있다.
- **`.gitignore` 파일**에 제외할 파일의 패턴을 기술한다.

```text
oss@Ubuntu:~/libgit2$ cat .gitignore
/build/
.DS_Store
*~
.*.swp
/tags
CMakeSettings.json
.vs
.idea
*.[oa]
!lib.a
```

| 패턴 | 의미 |
|---|---|
| `/build/` | `build` 디렉터리 전체 제외 |
| `*~` | `~`로 끝나는 모든 파일 제외 |
| `*.[oa]` | 확장자가 `.o` 또는 `.a`인 파일 제외 |
| `!lib.a` | `!`는 예외: 확장자 `.a` 중에서 `lib.a` 파일은 포함 |

- 패턴에는 쉘의 와일드카드(`*`, `?`, `[ ]`)를 쓴다. → [8주차 메타문자](../week08-shell-vi-editor/8-1-shell-overview.md)

---

## 4. 변경된 내용을 상세하게 확인하기: `diff`

```text
oss@Ubuntu:~/libgit2$ vi AUTHORS
... 마지막 행에 임의의 영문 이름 추가 및 저장(:wq)
oss@Ubuntu:~/libgit2$ git diff
diff --git a/AUTHORS b/AUTHORS
index e2aecb921..93b5359fd 100644
--- a/AUTHORS
+++ b/AUTHORS
@@ -78,3 +78,4 @@ Trent Mick
 Vicent Marti
 Lee Gyuwon
 test user
+old user
```

| 명령 | 비교 대상 |
|---|---|
| `git diff` | **워킹 디렉터리**와 **Staging Area**를 비교한다(아직 Stage하지 않은 변경). |
| `git diff --staged` | **Staging Area**와 **저장소에 커밋한 것**을 비교한다(다음에 커밋될 변경). |

- 출력에서 `+`로 시작하는 줄은 추가된 줄, `-`로 시작하는 줄은 삭제된 줄이다. `@@ -78,3 +78,4 @@`는 변경 위치(원래 78번째 줄부터 3줄 → 78번째 줄부터 4줄)이다.

---

## 5. 변경 사항 커밋하기: `commit`

```text
oss@Ubuntu:~/libgit2$ git commit
# 변경 사항에 대한 커밋 메시지를 입력하십시오. '#' 문자로 시작하는
# 줄은 무시되고, 메시지를 입력하지 않으면 커밋이 중지됩니다.
#
(생략...)
#
# 커밋하도록 정하지 않은 변경 사항:
#       수정함:        AUTHORS
:q!
oss@Ubuntu:~/libgit2$ git commit -m "commit test..."
[main 42825e4f5] commit test...
 2 files changed, 3 insertions(+)
 create mode 100644 README
```

- 옵션 없이 `git commit`을 실행하면 설정한 편집기(vi)가 열려 커밋 메시지를 입력받는다. 메시지 없이 `:q!`로 나가면 커밋이 중지된다.
- `-m` 옵션으로 메시지를 명령줄에서 바로 지정할 수 있다.
- 출력의 `main`은 브랜치 이름, `42825e4f5`는 커밋의 체크섬이다.

### Staging Area 생략하기: `commit -a`

```text
oss@Ubuntu:~/libgit2$ git commit -a -m 'new version'
```

- Tracked 파일을 Staging Area에 보관하고(`git add`) 다시 로컬 저장소에 보관하는(`git commit`) 두 번의 명령을 한 번으로 해결한다.
- `-a` 옵션을 쓰면 수정된 모든 Tracked 파일이 자동으로 커밋에 포함된다. 커밋할 필요가 없는 파일도 함께 커밋될 수 있으므로 주의해야 한다(권장하지 않음).
- ⚠ **주의**: `-a`는 **이미 Tracked인 파일의 수정 · 삭제**만 자동으로 Stage한다. Untracked 파일(새 파일, `.gitignore`로 제외한 파일)은 포함되지 않으므로 새 파일은 먼저 `git add`해야 한다.

---

## 6. 파일 삭제하기: `rm`

- Staging Area에 있는 Tracked 파일을 삭제한다.
  - Staging Area에서 삭제되면 **실제 디렉터리에서도 삭제**되므로 주의해야 한다.
  - 강제로 삭제하려면 **`-f`**, Staging Area에서만 삭제하려면(파일은 남김) **`--cached`** 를 쓴다.

```text
oss@Ubuntu:~/C$ git add rmtest.c
oss@Ubuntu:~/C$ git status
현재 브랜치 master
커밋할 변경 사항:
	새 파일:       rmtest.c
oss@Ubuntu:~/C$ git rm rmtest.c
error: 다음 파일이 인덱스에 스테이징한 변경 사항이 있습니다:
    rmtest.c
(파일을 유지하려면 --cached 옵션, 강제로 제거하려면 -f 옵션을 사용하십시오)
oss@Ubuntu:~/C$ git rm --cached rmtest.c
```

| 명령 | 결과 |
|---|---|
| `git rm 파일` | 저장소 관리 대상과 실제 디렉터리에서 모두 삭제 |
| `git rm -f 파일` | Stage된 변경이 있어도 강제로 삭제 |
| `git rm --cached 파일` | Staging Area(관리 대상)에서만 삭제하고 실제 파일은 남김 → Untracked가 됨 |

---

## 7. 파일 이름 변경하기: `mv`

- Git은 파일 이름(이름 변경 이력)을 따로 관리하는 기능은 없지만, 파일 이름을 바꾸는 명령은 있다.
- 파일 이름 변경은 단축 명령 **`git mv`** 로 할 수 있다.

```text
oss@Ubuntu:~/C$ cp ../libgit2/README.md .
oss@Ubuntu:~/C$ git status
추적하지 않는 파일:
	README.md
oss@Ubuntu:~/C$ mv README.md README          ← 일반 mv: Git은 여전히 Untracked
oss@Ubuntu:~/C$ git status
추적하지 않는 파일:
	README
oss@Ubuntu:~/C$ git add README
oss@Ubuntu:~/C$ git status
커밋할 변경 사항:
	새 파일:       README
oss@Ubuntu:~/C$ git mv README README.md      ← git mv: 이름 변경이 Staging Area에 반영
oss@Ubuntu:~/C$ git status
커밋할 변경 사항:
	새 파일:       README.md
```

- `git mv README README.md`는 다음 세 명령을 한 번에 실행한 것과 같다.

```text
$ mv README README.md
$ git rm --cached README
$ git add README.md
```

---

[🏠 14주차 학습 가이드](README.md) · [◀ 14-3. Git 설치 · 설정과 저장소 만들기](14-3-git-setup-repository.md) · 다음: [14-5. 커밋 히스토리 조회하기 ▶](14-5-commit-history.md)
