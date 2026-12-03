# Week 02: LINUX 실습 환경 구축

[🏠 오픈소스소프트웨어](../README.md)

오픈소스소프트웨어 2주차 정리이다. VirtualBox로 가상 머신을 만들고 Ubuntu를 설치하여 실습 환경을 구축한다.

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 2-1 | [VirtualBox와 Ubuntu 설치](2-1-virtualbox-ubuntu-setup.md) | Hyper-V 끄기, CPU 가상화(VT-x, AMD-V), 호스트 · 게스트 용어, 가상 머신 생성(VDI, 동적 할당), 가상 머신 설정(PAE/NX), 게스트 확장, 공유 폴더, 한글 입력 |

## 핵심 정리

- **VirtualBox 용어**
  - 호스트 컴퓨터는 VirtualBox가 설치되는 물리적인 하드웨어이고, 호스트 OS는 그 컴퓨터에서 쓰는 운영체제이다.
  - 가상 머신은 VirtualBox가 만든 가상의 컴퓨터이고, 게스트 OS는 가상 머신 안에서 동작하는 운영체제이다.
- **설치 전 준비**
  - Windows의 Hyper-V를 끄고, BIOS에서 Intel VT-x 또는 AMD-V를 켠다.
- **가상 디스크**
  - VDI는 VirtualBox, VHD는 마이크로소프트, VMDK는 VMware의 가상 하드 디스크 형식이다.
  - 고정 크기는 속도가 우선일 때, 동적 할당은 디스크 크기가 바뀔 수 있을 때 쓴다.
- **설치 후 설정**
  - 게스트 확장을 설치하면 화면 크기 조정, 클립보드 공유, 공유 폴더를 쓸 수 있다.
  - 공유 폴더를 쓰려면 `sudo adduser <사용자> vboxsf`로 사용자를 `vboxsf` 그룹에 넣는다.
