from dataclasses import dataclass

import psutil


@dataclass
class MemoryData:
    total: int
    used: int
    free: int
    percent: float


class MemoryManager:
    def get_integrated_data(self):
        memory = psutil.virtual_memory()
        # free가 아니라 available을 써야 작업 관리자의 '사용 가능'과 같은 뜻이 된다.
        return MemoryData(memory.total, memory.total - memory.available, memory.available, memory.percent)
