import sys, json, csv, os, re
from datetime import datetime

def process_traffic_counts(fp):
    """参数：原始 JSON 的绝对路径"""
    with open(fp, 'r', encoding='utf-8') as f:
        raw = json.load(f)
    rows = []
    for camera_name, imgs in raw.items():
        for img_name, cnt in imgs.items():
            ts_str = img_name.rsplit('.', 1)[0]     # 2019-7-1-10-0
            dt = datetime.strptime(ts_str, "%Y-%m-%d-%H-%M")
            rows.append({
                'cameraName': camera_name,
                'ts': dt.isoformat(sep='T'),
                'side': 'inbound',
                'cnt': cnt.get('inbound', 0)
            })
            rows.append({
                'cameraName': camera_name,
                'ts': dt.isoformat(sep='T'),
                'side': 'outbound',
                'cnt': cnt.get('outbound', 0)
            })
    return rows     # list[dict]

def process_camera(fp):
    """参数：原始 JSON 的绝对路径"""
    with open(fp, 'r', encoding='utf-8') as f:
        g = json.load(f)
    sensors = g['sensor-dictionary']
    rows = []
    for idx, (coord, desc) in sensors.items():
        lat, lon = coord
        # 从字符串中解析方向，如 “IL 21 at IL 132 North-inbound”
        m = re.search(r'\b(North|South|East|West)\b', desc, flags=re.I)
        direction = m.group(0).capitalize() if m else "Unknown"
        side = desc.split('-')[-1].lower()
        rows.append({
            'name': desc,
            'latitude': lat,
            'longitude': lon,
            'direction': direction,
            'side': side
        })
    return rows

if __name__ == '__main__':
    # 支持命令如下：
    # 1. python 脚本文件名 traffic-counts json文件路径
    # 2. python 脚本文件名 camera json文件路径
    cmd = sys.argv[1]
    file_path = sys.argv[2]
    if cmd == 'traffic-counts':
        print(json.dumps(process_traffic_counts(file_path)))
    elif cmd == 'camera':
        print(json.dumps(process_camera(file_path)))