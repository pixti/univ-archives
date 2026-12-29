import platform
import psutil
import winreg


def format_bytes(value, unit="GB"):
    """
    Byte 단위의 값을 지정한 단위로 변환합니다.

    지원 단위:
    Byte
    MB
    GB

    변환 기준:
    1 MB = 1024^2 Byte
    1 GB = 1024^3 Byte
    """
    if unit == "Byte":
        return f"{value:,.0f} Byte"
    if unit == "MB":
        return f"{value / (1024 ** 2):,.2f} MB"
    if unit == "GB":
        return f"{value / (1024 ** 3):,.2f} GB"

    # 잘못된 단위가 들어오는 경우 기본값으로 GB 사용
    return f"{value / (1024 ** 3):,.2f} GB"


def get_cpu_name():
    """
    Windows 레지스트리에서 실제 CPU 모델명을 가져옵니다.
    platform.processor()는 Windows에서
    'AMD64 Family 25 Model ...'과 같은 식별 정보를
    반환하는 경우가 있기 때문에 사용하지 않습니다.
    """
    try:
        key = winreg.OpenKey(
            winreg.HKEY_LOCAL_MACHINE,
            r"HARDWARE\DESCRIPTION\System\CentralProcessor\0"
        )
        cpu_name, _ = winreg.QueryValueEx(
            key,
            "ProcessorNameString"
        )
        winreg.CloseKey(key)
        return cpu_name.strip()
    except Exception:
        # Windows 레지스트리를 읽지 못하는 경우를 대비한 fallback
        return platform.processor() or "알 수 없음"


def get_os_info():
    """
    운영체제 및 컴퓨터 기본 정보를 가져옵니다.
    """
    return {
        "os": platform.system(),
        "release": platform.release(),
        "version": platform.version(),
        "computer": platform.node(),
        "architecture": platform.machine(),
        "processor": get_cpu_name()
    }


def get_memory_info():
    """
    시스템 전체 메모리 정보를 가져옵니다.
    """
    memory = psutil.virtual_memory()
    return {
        "total": memory.total,
        "used": memory.used,
        "available": memory.available,
        "percent": memory.percent
    }


def get_disk_info():
    """
    컴퓨터에 연결된 디스크/파티션의 정보를 가져옵니다.
    """
    disks = []
    partitions = psutil.disk_partitions(all=False)

    for partition in partitions:
        try:
            usage = psutil.disk_usage(partition.mountpoint)
            disks.append({
                "device": partition.device,
                "mountpoint": partition.mountpoint,
                "total": usage.total,
                "used": usage.used,
                "free": usage.free,
                "percent": usage.percent
            })
        except (PermissionError, OSError):
            # 접근할 수 없는 드라이브는 건너뜁니다.
            continue

    return disks
