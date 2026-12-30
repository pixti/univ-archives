# Week 01: ADT와 알고리즘 분석

[🏠 자료구조](../README.md) · **1주차 학습 가이드** · [1-1](1-1-data-structures-and-adt.md) · [1-2](1-2-recursion-and-induction.md) · [1-3](1-3-algorithm-performance.md) · [1-4](1-4-java-review.md) · [📮 과제 1](../assignments/hw1-basics/README.md)

다음: [1-1. 자료구조 소개 · 시스템 생명 주기 · 알고리즘 · ADT ▶](1-1-data-structures-and-adt.md)

자료구조(GA1004) 1주차 정리이다. 교안 5종(강의소개 · 도입 · 재귀와 귀납적 사고 · 알고리즘의 성능 · 자바 복습)과 1~3차시 수업 녹음 내용을 빠짐없이 반영하고, 교안의 모든 시각 자료를 SVG로 재현하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 과제 감점 요소, 교안 오타 |
| ★ | 시험 출제 예상, 과제 평가 핵심 기준 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 실전 비유 |
| ❌ / ✅ | 잘못된 설계 · 코드 / 개선된 설계 · 코드 |

## 강의 개요 및 평가 기준 (0강)

- **교과목**: 자료구조 (Data Structure, GA1004) — 2026학년도 1학기, 이현아 교수
- **참고 교재**:
  - *쉽게 배우는 자료구조 with 자바* (문병로, 한빛아카데미, 2022)
  - *자바와 함께하는 자료구조의 이해* (양성봉, 생능출판사, 2017)
  - *Data Structures and Algorithms in Java* (Goodrich, Tamassia & Goldwasser, 2016)
  - *Fundamentals of Data Structures in C++* (Horowitz, Sahni & Mehta)
- **평가 비중**: 중간고사 35% · 기말고사 35% · 과제 20% · 출석 5% · 태도 5%
  - 시험은 이론과 **손코딩**을 포함해 문항 수가 많다.
  - 과제에서 **자바 표준 자료구조 클래스(`java.util.*`) 사용 시 큰 감점 / 0점**, 지정 제출 양식 미준수 시 감점, 표절 시 마이너스 점수(만점 × -1).
  - 평가 원칙: **구동의 정확성 · 자료구조 이론 이해도 · 코드 가독성/유지보수성과 설계의 적절성**.
  - 과제 점수 10/20 미만 시 B+ 이하, 백준 Bronze III 달성 시 B 이상 부여.

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 1-1 | [자료구조 소개 · SLC · 알고리즘 · ADT](1-1-data-structures-and-adt.md) | 자료구조 분류, 자바 컬렉션 금지 원칙, 시스템 생명 주기 5단계, 테스트 케이스 $2^k$, 고품질 SW 목표 · 네이밍, 알고리즘 5대 요건, 추상화 · 캡슐화 · ADT 4단계 | 자료구조 분류도, 자바 컬렉션 계층, 교과 관계도, ADT 4단계 |
| 1-2 | [재귀(자기호출)와 귀납적 사고](1-2-recursion-and-induction.md) | 재귀와 수학적 귀납법, 등차수열(보약) vs 피보나치(독약), 하노이 탑, 재귀 선택 정렬, DFS 6단계, 이진 탐색(비재귀/재귀), 조건문 최적화 팁, 칸토어 집합 | 호출 스택 vs 피보나치 트리, 하노이 3단계, 선택 정렬, DFS 6단계, 이진 탐색 추적 |
| 1-3 | [알고리즘의 성능 분석](1-3-algorithm-performance.md) | 정성/정량 평가, 측정 vs 분석, 공간 복잡도(반복 vs 재귀), 단계 수 규칙, ★ 단계 수 테이블 3대 예제(`2n+3`, `4n+2`, `2n²-1`), 4종 분석(상각분석 포함), ★ Big-O · $\Omega$ · $\Theta$ 증명과 증가율 | $O$/$\Omega$/$\Theta$ 그래프, O-포함 관계, 증가율 곡선, 행렬 전치 상삼각 |
| 1-4 | [자료구조를 위한 자바 복습](1-4-java-review.md) | 클래스(ADT) · `private` · ECB 원칙 · `numItems`, `final int` 상수, `if-else if-else`, 배열 Call by Value, 상속, 인터페이스, `Comparable`, 제네릭, 예외 처리(`throw` vs `throws`), 메모리 구조 · GC | 클래스 구조, 배열 값 복사(Stack/Heap), 메모리 분할 방식 |

## 📮 연계 과제

- [과제 1: Basics (수기 연습문제 + 프로그래밍 4문항 + 공통·개인 피드백 반영 리팩터링)](../assignments/hw1-basics/README.md)

---

[🏠 자료구조](../README.md) · **1주차 학습 가이드** · [1-1](1-1-data-structures-and-adt.md) · [1-2](1-2-recursion-and-induction.md) · [1-3](1-3-algorithm-performance.md) · [1-4](1-4-java-review.md) · [📮 과제 1](../assignments/hw1-basics/README.md)
