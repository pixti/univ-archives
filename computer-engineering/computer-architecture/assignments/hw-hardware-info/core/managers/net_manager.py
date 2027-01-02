import socket

import psutil

FAMILY_NAMES = {socket.AF_INET: "IPv4", socket.AF_INET6: "IPv6"}


class NetManager:
    """연결된 인터페이스만 {이름: 정보} 사전으로 돌려준다."""

    def get_integrated_data(self):
        counters = psutil.net_io_counters(pernic=True)
        status = psutil.net_if_stats()
        result = {}
        for name, addresses in psutil.net_if_addrs().items():
            if name not in counters or not (name in status and status[name].isup):
                continue
            ip = [a for a in addresses if a.family in FAMILY_NAMES]
            if not ip:
                continue
            chosen = min(ip, key=lambda a: a.family != socket.AF_INET)   # IPv4를 먼저 고른다
            io = counters[name]
            result[name] = {
                "device_name": name, "family": FAMILY_NAMES[chosen.family], "ip": chosen.address,
                "bytes_sent": io.bytes_sent, "bytes_recv": io.bytes_recv,
                "packets_sent": io.packets_sent, "packets_recv": io.packets_recv,
            }
        return result
