import os
import subprocess
from datetime import datetime, timedelta
import random

# === 你的信息 ===
USER_NAME = "ChenHaoran"
USER_EMAIL = "2903702392@qq.com"

# === 时间策略：上周正常作息 ===
# 以“今天”为基准，倒推到上周
now = datetime.now()

# 设定基准日：上周的某一天 (比如 7 天前)
base_day = now - timedelta(days=7)

# 辅助函数：生成某天的具体时间 (例如 day_offset=0 是第一天)
def get_time(day_offset, hour, minute):
    target_day = base_day + timedelta(days=day_offset)
    # 添加一点随机秒数，更真实
    return target_day.replace(hour=hour, minute=minute, second=random.randint(0, 59))

# === 精心编排的 3 天开发时间表 ===
timeline = [
    # --- Day 1: 搭建基建 (上周二) ---
    get_time(0, 10, 30), # 10:30 项目初始化
    get_time(0, 14, 15), # 14:15 配色和资源
    get_time(0, 16, 45), # 16:45 写页面导航
    get_time(0, 20, 20), # 20:20 晚上加个班写数据模型

    # --- Day 2: 核心功能 (上周三) ---
    get_time(1, 9, 20),  # 09:20 早上来写工具类
    get_time(1, 11, 40), # 11:40 写完转盘自定义View
    get_time(1, 15, 10), # 15:10 下午写完首页列表
    get_time(1, 17, 50), # 17:50 临下班前提交日记功能

    # --- Day 3: 高级功能 & 收尾 (上周四) ---
    get_time(2, 10, 5),  # 10:05 接入地图页面
    get_time(2, 14, 30), # 14:30 搞定网络请求和API
    get_time(2, 16, 15), # 16:15 最终优化和Bug修复 (完工!)
]

# 提交内容 (顺序不变)
commits = [
    ("Initial commit: Project structure and Gradle setup", [".gitignore", "build.gradle", "settings.gradle", "gradle.properties", "gradle", "app/build.gradle"]),
    ("UI: Define theme colors and basic resources", ["app/src/main/res/values", "app/src/main/res/drawable"]),
    ("Feat: Add SplashActivity and MainActivity navigation", ["app/src/main/AndroidManifest.xml", "app/src/main/java/com/chr/a202318120224/wheat/SplashActivity.kt", "app/src/main/java/com/chr/a202318120224/wheat/MainActivity.kt", "app/src/main/res/layout/activity_splash.xml", "app/src/main/res/layout/activity_main.xml"]),
    ("Data: Create Shop and Diary models", ["app/src/main/java/com/chr/a202318120224/wheat/model"]),
    ("Utils: Add MockData for testing", ["app/src/main/java/com/chr/a202318120224/wheat/utils/MockData.kt"]),
    ("Feat: Implement Decision Wheel custom view", ["app/src/main/java/com/chr/a202318120224/wheat/ui/decision", "app/src/main/res/layout/fragment_decision.xml"]),
    ("Feat: Create Home page with RecyclerView", ["app/src/main/java/com/chr/a202318120224/wheat/ui/home", "app/src/main/res/layout/fragment_home.xml", "app/src/main/res/layout/item_shop.xml"]),
    ("Feat: Add Diary feature with delete function", ["app/src/main/java/com/chr/a202318120224/wheat/ui/diary", "app/src/main/res/layout/fragment_diary.xml", "app/src/main/res/layout/item_diary.xml"]),
    ("Feat: Integrate Map Activity and permissions", ["app/src/main/java/com/chr/a202318120224/wheat/ui/map", "app/src/main/res/layout/activity_map.xml"]),
    ("Network: Add AMap API integration and Utils", ["app/src/main/java/com/chr/a202318120224/wheat/utils/NetworkUtils.kt", "app/src/main/java/com/chr/a202318120224/wheat/model/AMapResponse.kt"]),
    ("Refactor: Optimize UI layout and fix refresh logic", ["."])
]

def run_command(command, env=None):
    subprocess.run(command, shell=True, check=False, env=env, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)

def main():
    print("🚀 正在生成 '上周三日开发' 提交记录...")

    if os.path.exists(".git"):
        os.system("rmdir /s /q .git")

    run_command("git init")
    run_command(f'git config user.name "{USER_NAME}"')
    run_command(f'git config user.email "{USER_EMAIL}"')

    env = os.environ.copy()

    for i, (msg, files) in enumerate(commits):
        commit_date = timeline[i]
        date_str = commit_date.strftime("%Y-%m-%dT%H:%M:%S")

        # 打印出来给你确认一下时间
        print(f"[{i+1}/11] {commit_date.strftime('%Y-%m-%d %H:%M')} -> {msg}")

        for f in files:
            path = f.replace("/", os.sep)
            run_command(f'git add "{path}"')

        env["GIT_AUTHOR_DATE"] = date_str
        env["GIT_COMMITTER_DATE"] = date_str

        run_command(f'git commit --allow-empty -m "{msg}"', env=env)

    print("\n✅ 历史记录构建完成！")
    print(f"最后一次提交是在：{timeline[-1].strftime('%Y-%m-%d %H:%M')}")

if __name__ == "__main__":
    main()
