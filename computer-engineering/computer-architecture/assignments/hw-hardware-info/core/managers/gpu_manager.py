from dataclasses import dataclass

from core.wmi_query import query


@dataclass
class GPUData:
    model: str
    driver_version: str


class GPUManager:
    def __init__(self):
        self.data = [
            GPUData(card.get("Name") or "알 수 없음", card.get("DriverVersion") or "-")
            for card in query("Win32_VideoController", "Name", "DriverVersion")
        ]

    def get_integrated_data(self):
        return self.data
