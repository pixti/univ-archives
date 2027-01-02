import psutil


class DiskManager:
    """누적 읽기 · 쓰기 바이트를 돌려준다. 드라이브별 용량은 DiskWidget이 직접 조회한다."""

    def get_integrated_data(self):
        counters = psutil.disk_io_counters()
        if counters is None:
            return {"read_bytes": 0, "write_bytes": 0}
        return {"read_bytes": counters.read_bytes, "write_bytes": counters.write_bytes}
