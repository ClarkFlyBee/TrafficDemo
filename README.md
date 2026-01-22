# 大创前后端使用说明

## 项目部署

1. 创建数据库（建议命名为traffic，或者自己起名字然后在后续后端配置中修改），使用traffic.sql创建表结构与表中数据

- 数据来自STREET数据集JSON数据解析
  - 目前直接用一个SQL文件加载结构与数据，文件太大，使用了压缩包，现在暂时想不出更好的方法
- 数据库表结构说明见 [数据库设计文档](/database%20design.md) 
- （目前数据库只涉及交通流量数据，大模型对话持久化相关内容未实现）
- 当前数据库使用MySQL，需要配置在自己的主机上
  - 更符合开发规范的做法应该是与其他环境一样，统一集成在Docker上

2. 后端配置。后端配置文件在 `backend\src\main\resources\application.yml` ，主要修改以下内容：

```yaml
  ……  
  datasource:
    # 如果修改了数据库命名，同样需要修改traffic为你自己的数据库名
    url: jdbc:mysql://localhost:3306/traffic?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: root          # 修改为你自己的用户名
    password: wcw246801357  # 修改为你自己的密码
    ……
```

3. 前端第三方库下载：在 /frontend 目录下，执行

``` shell
npm install
```

> 第三方库较多，下载需要一定时间且命令行中不会有进度展示，请耐心等待

4. 在项目根目录，启动 docker（MinIO、MongoDB、前端环境）
```shell
docker-compose up -d
```

5. 在 /backend 目录下，启动后端服务器
```shell
mvn spring-boot:run
```

6. 登录 localhost，查看前端界面

> 现在没有做导航页面，需要手动在网址上添加如/map，/chat来进入对应界面

## 界面问题说明

### 地图界面（/map）

现在的问题有：
- 默认打开坐标在北京，需要手动拖拽到美国位置
  - 理论上前端可以搞定（设置默认位置，但当时我尝试了没有成功）
- 默认缩放比例过小，热力图挤在一起
  - 需要手动放大地图来看
- 地图资源来自外网，网页无法正常加载
  - 需要科学上网，但仍然加载很慢
- **当前预测功能尚未集成实现在后端，目前只能在界面中选择时间段展示历史数据渲染的热力图**

### 大模型对话界面（/chat）

现在的问题有：
- 图片要从本地自己上传
- 大模型的回答自动为md格式，没有做渲染（回答中会有**这样的符号出现）
- 大模型本身预设的prompt没有集成进代码
  - 当时许辰溢给的基于Python的prompt如下所示，后续需要在后端中实现类似逻辑，现在相当于没有预设prompt（具体实现仍需学习探索）
  
  ```python
    from openai import OpenAI  # 确保正确引入 OpenAI 类

    def ask_question(question, api_key="sk-9vy8b5W2nvn3qE2k2f08Bc7a87B44e31A188B43f024077A6", api_base="https://vip.apiyi.com/v1", model_path="cld-3-7-sonnet-20250219"):
        """使用 OpenAI API 生成问题的回复"""
        # 初始化 OpenAI 客户端
        client = OpenAI(api_key=api_key, base_url=api_base)

        # 预定义分类标准
        prompt_template = """你是一位交通流量分类专家，请根据以下规则对交通情况进行分类：

        【分类标准】
        1. 极畅通：车流量 0–10 辆/分钟，且平均车速 ≥ 60 km/h。
        2. 畅通：车流量 11–30 辆/分钟，且平均车速 ≥ 40 km/h。
        3. 轻度拥堵：车流量 31–50 辆/分钟，或平均车速 30–40 km/h。
        4. 中度拥堵：车流量 51–80 辆/分钟，或平均车速 15–30 km/h。
        5. 重度拥堵：车流量 81–120 辆/分钟，或平均车速 5–15 km/h。
        6. 严重拥堵：车流量 >120 辆/分钟，或平均车速 < 5 km/h。

        【说明】
        - 如果车流量与车速的分类结果不一致，取“更严重”的等级。
        - 只输出一个分类标签，例如：【极畅通】、【轻度拥堵】、【严重拥堵】。

        用户提供的数据：{question}
        请直接输出对应的分类标签。"""


        # 拼接完整 prompt
        prompt = prompt_template.format(question=question)

        payload = {
            "model": model_path,
            "messages": [
                {"role": "user", "content": prompt}
            ],
            "max_tokens": 200,
        }

        try:
            result = client.chat.completions.create(**payload)
            response = result.choices[0].message.content.strip()
            return response
        except Exception as e:
            return f"Error: {str(e)}"

    if __name__ == "__main__":
        # 从本地 txt 文件读取问题
        with open("question.txt", "r", encoding="utf-8") as f:
            question = f.read().strip()

        response = ask_question(question)
        print("AI的回答:", response)
  ```
- 大模型调用有问题
  - 当时许辰溢给的例子是OpenAI的API，我自己测试用的是智谱清言的API
  - 2026-1-17 测试发现无法调用ZhipuAPI，尚未解决