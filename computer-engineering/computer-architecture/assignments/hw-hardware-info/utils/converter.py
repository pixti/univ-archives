UNITS = ("B", "KB", "MB", "GB", "TB")


def format_smart_size(value, is_speed=False):
    """바이트 수를 알맞은 단위로 바꾼다 (1 KB = 1024 B). 예: 1536 → '1.50 KB'"""
    size, unit = float(value), UNITS[0]
    for unit in UNITS:
        if abs(size) < 1024 or unit == UNITS[-1]:
            break
        size /= 1024
    text = f"{int(size)} {unit}" if unit == "B" else f"{size:.2f} {unit}"
    return f"{text}/s" if is_speed else text
