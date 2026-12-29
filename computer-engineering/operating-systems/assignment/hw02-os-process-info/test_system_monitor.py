"""
운영체제 및 실시간 프로세스 정보 모니터 검증 테스트

실행: python -m unittest test_system_monitor -v
"""

import os
import queue
import tkinter as tk
import unittest
from unittest.mock import patch

from main import SystemMonitorApp
from process_manager import ProcessManager
from system_info import (
    format_bytes,
    get_cpu_name,
    get_disk_info,
    get_memory_info,
    get_os_info,
)


class SystemInfoTests(unittest.TestCase):
    """system_info 모듈 단위 변환 및 시스템 정보 조회 검증"""

    def test_format_bytes_units_and_fallback(self):
        self.assertEqual(format_bytes(0, "Byte"), "0 Byte")
        self.assertEqual(format_bytes(1024, "Byte"), "1,024 Byte")
        self.assertEqual(format_bytes(1024 ** 2, "MB"), "1.00 MB")
        self.assertEqual(format_bytes(1024 ** 3, "GB"), "1.00 GB")
        self.assertEqual(format_bytes(2 * (1024 ** 3), "UNKNOWN"), "2.00 GB")

    def test_get_cpu_name(self):
        name = get_cpu_name()
        self.assertIsInstance(name, str)
        self.assertTrue(len(name.strip()) > 0)

    def test_get_os_info(self):
        info = get_os_info()
        expected_keys = {"os", "release", "version", "computer", "architecture", "processor"}
        self.assertEqual(set(info.keys()), expected_keys)
        for key in expected_keys:
            self.assertIsInstance(info[key], str)
            self.assertTrue(len(info[key]) > 0)

    def test_get_memory_info(self):
        mem = get_memory_info()
        self.assertEqual(set(mem.keys()), {"total", "used", "available", "percent"})
        self.assertGreater(mem["total"], 0)
        self.assertGreaterEqual(mem["used"], 0)
        self.assertGreaterEqual(mem["available"], 0)
        self.assertGreaterEqual(mem["percent"], 0.0)
        self.assertLessEqual(mem["percent"], 100.0)

    def test_get_disk_info(self):
        disks = get_disk_info()
        self.assertIsInstance(disks, list)
        self.assertGreater(len(disks), 0)
        for disk in disks:
            self.assertEqual(
                set(disk.keys()),
                {"device", "mountpoint", "total", "used", "free", "percent"},
            )
            self.assertGreater(disk["total"], 0)
            self.assertGreaterEqual(disk["used"], 0)
            self.assertGreaterEqual(disk["free"], 0)


class ProcessManagerTests(unittest.TestCase):
    """process_manager 모듈 프로세스 수집 및 백그라운드 스레드 검증"""

    def test_format_runtime(self):
        self.assertEqual(ProcessManager.format_runtime(-5), "00:00:00")
        self.assertEqual(ProcessManager.format_runtime(0), "00:00:00")
        self.assertEqual(ProcessManager.format_runtime(3661), "01:01:01")
        self.assertEqual(ProcessManager.format_runtime(86400 + 3661), "1일 01:01:01")

    def test_get_processes_contains_current_process(self):
        manager = ProcessManager(queue.Queue(), interval=1.0)
        processes = manager.get_processes()
        self.assertGreater(len(processes), 0)

        current_pid = os.getpid()
        matched = [p for p in processes if p["pid"] == current_pid]
        self.assertEqual(len(matched), 1)

        proc = matched[0]
        expected_keys = {
            "name",
            "pid",
            "ppid",
            "status",
            "create_time",
            "runtime",
            "cpu",
            "memory",
            "memory_percent",
        }
        self.assertEqual(set(proc.keys()), expected_keys)
        self.assertGreaterEqual(proc["cpu"], 0.0)
        self.assertLessEqual(proc["cpu"], 100.0)
        self.assertGreaterEqual(proc["memory"], 0)

    def test_background_thread_lifecycle(self):
        q = queue.Queue()
        manager = ProcessManager(q, interval=5.0)
        manager.start()
        try:
            initial = q.get(timeout=45.0)
            self.assertIsInstance(initial, list)
            self.assertGreater(len(initial), 0)

            manager.set_interval(2.0)
            manager.refresh_now()
            refreshed = q.get(timeout=45.0)
            self.assertIsInstance(refreshed, list)
            self.assertGreater(len(refreshed), 0)
        finally:
            manager.stop()
            manager.thread.join(timeout=5.0)

        self.assertFalse(manager.thread.is_alive())


class GuiSmokeTests(unittest.TestCase):
    """SystemMonitorApp GUI 위젯, 단위 변경, 주기 설정 및 정렬 검증"""

    def _create_app(self):
        try:
            root = tk.Tk()
        except tk.TclError as exc:
            self.skipTest(f"Tkinter display unavailable: {exc}")
        root.withdraw()
        # GUI 스모크 테스트에서는 실제 수백 개 프로세스 수집 대기를 피하기 위해
        # 백그라운드 수집 메서드만 경량화하여 스레드 누수와 경합을 방지한다.
        init_patch = patch.object(ProcessManager, "_initialize_cpu_measurement", return_value=None)
        proc_patch = patch.object(ProcessManager, "get_processes", return_value=[])
        init_patch.start()
        proc_patch.start()
        self.addCleanup(proc_patch.stop)
        self.addCleanup(init_patch.stop)
        app = SystemMonitorApp(root)
        return app

    def _destroy_app(self, app):
        thread = app.process_manager.thread
        try:
            app.on_close()
        finally:
            if thread is not None:
                thread.join(timeout=2.0)

    def test_initial_system_labels_populated(self):
        app = self._create_app()
        try:
            self.assertIn("운영체제:", app.os_label.cget("text"))
            self.assertIn("전체 용량:", app.memory_label.cget("text"))
            self.assertIn("전체:", app.disk_label.cget("text"))
        finally:
            self._destroy_app(app)

    def test_update_process_table_and_change_unit(self):
        app = self._create_app()
        try:
            sample = [
                {
                    "name": "alpha.exe",
                    "pid": 100,
                    "ppid": 1,
                    "status": "running",
                    "create_time": "2026-09-29 10:00:00",
                    "runtime": "01:00:00",
                    "cpu": 12.5,
                    "memory": 1024 ** 3,
                    "memory_percent": 3.0,
                },
                {
                    "name": "beta.exe",
                    "pid": 200,
                    "ppid": 1,
                    "status": "running",
                    "create_time": "2026-09-29 10:05:00",
                    "runtime": "00:55:00",
                    "cpu": 1.25,
                    "memory": 512 * (1024 ** 2),
                    "memory_percent": 1.5,
                },
            ]
            app.update_process_table(sample, update_time=True)
            first_timestamp = app.last_update_label.cget("text")
            self.assertIn("마지막 프로세스 정보 갱신:", first_timestamp)
            self.assertEqual(len(app.tree.get_children()), 2)

            # 단위 변경 시 기존 timestamp를 유지하고 표시 단위만 바꾼다
            app.unit_var.set("MB")
            app.change_unit()
            self.assertEqual(app.last_update_label.cget("text"), first_timestamp)
            alpha_values = app.tree.item(app.process_items[100], "values")
            self.assertEqual(alpha_values[7], "1,024.00 MB")

            # 종료된 프로세스(pid=200)가 목록에서 제거되는지 확인
            app.update_process_table([sample[0]], update_time=False)
            self.assertNotIn(200, app.process_items)
            self.assertEqual(len(app.tree.get_children()), 1)
        finally:
            self._destroy_app(app)

    def test_change_interval_clamping_and_invalid_input(self):
        app = self._create_app()
        try:
            app.interval_var.set("0.01")
            app.change_interval()
            self.assertEqual(app.interval_var.get(), "0.1")
            self.assertEqual(app.interval_status.cget("text"), "현재 주기: 0.1초")

            app.interval_var.set("120")
            app.change_interval()
            self.assertEqual(app.interval_var.get(), "60.0")
            self.assertEqual(app.interval_status.cget("text"), "현재 주기: 60.0초")

            app.interval_var.set("invalid")
            app.change_interval()
            self.assertEqual(app.interval_var.get(), "1")
        finally:
            self._destroy_app(app)

    def test_sort_processes_numeric_memory_and_string(self):
        app = self._create_app()
        try:
            sample = [
                {
                    "name": "zeta.exe",
                    "pid": 20,
                    "ppid": 1,
                    "status": "running",
                    "create_time": "2026-09-29 10:00:00",
                    "runtime": "00:10:00",
                    "cpu": 5.0,
                    "memory": 300 * (1024 ** 2),
                    "memory_percent": 1.0,
                },
                {
                    "name": "Alpha.exe",
                    "pid": 100,
                    "ppid": 1,
                    "status": "running",
                    "create_time": "2026-09-29 10:00:00",
                    "runtime": "00:20:00",
                    "cpu": 25.0,
                    "memory": 100 * (1024 ** 2),
                    "memory_percent": 0.5,
                },
                {
                    "name": "mid.exe",
                    "pid": 3,
                    "ppid": 1,
                    "status": "running",
                    "create_time": "2026-09-29 10:00:00",
                    "runtime": "00:30:00",
                    "cpu": 10.0,
                    "memory": 200 * (1024 ** 2),
                    "memory_percent": 0.8,
                },
            ]
            app.unit_var.set("MB")
            app.update_process_table(sample, update_time=False)

            app.sort_processes("pid")
            pids = [int(app.tree.item(i, "values")[1]) for i in app.tree.get_children()]
            self.assertEqual(pids, [3, 20, 100])

            app.sort_processes("cpu")
            cpus = [app.tree.item(i, "values")[6] for i in app.tree.get_children()]
            self.assertEqual(cpus, ["5.00%", "10.00%", "25.00%"])

            app.sort_processes("memory")
            mems = [app.tree.item(i, "values")[7] for i in app.tree.get_children()]
            self.assertEqual(mems, ["100.00 MB", "200.00 MB", "300.00 MB"])

            app.sort_processes("name")
            names = [app.tree.item(i, "values")[0] for i in app.tree.get_children()]
            self.assertEqual(names, ["Alpha.exe", "mid.exe", "zeta.exe"])
        finally:
            self._destroy_app(app)


if __name__ == "__main__":
    unittest.main()
