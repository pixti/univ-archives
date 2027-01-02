import platform
from dataclasses import dataclass

import psutil

from core.wmi_query import query


@dataclass
class CPUData:
    model: str
    physical_cores: int
    logical_cores: int
    l1_cache: int      # 캐시 크기의 단위는 모두 KB
    l2_cache: int
    l3_cache: int
    usage: float = 0.0
    frequency: str = "-"


class CPUManager:
    """모델, 코어 수, 캐시는 시작할 때 한 번만 읽고 사용률과 속도만 매번 갱신한다."""

    def __init__(self):
        cpu = (query("Win32_Processor", "Name", "L2CacheSize", "L3CacheSize") or [{}])[0]
        # Win32_CacheMemory의 Level 값: 3 = L1, 4 = L2, 5 = L3
        levels = query("Win32_CacheMemory", "Level", "InstalledSize")
        self.data = CPUData(
            model=(cpu.get("Name") or platform.processor() or "알 수 없음").strip(),
            physical_cores=psutil.cpu_count(logical=False) or 0,
            logical_cores=psutil.cpu_count() or 0,
            l1_cache=sum(c.get("InstalledSize") or 0 for c in levels if c.get("Level") == 3),
            l2_cache=cpu.get("L2CacheSize") or 0,
            l3_cache=cpu.get("L3CacheSize") or 0,
        )

    def get_integrated_data(self):
        self.data.usage = psutil.cpu_percent()
        frequency = psutil.cpu_freq()
        self.data.frequency = f"{frequency.current / 1000:.2f} GHz" if frequency else "-"
        return self.data
