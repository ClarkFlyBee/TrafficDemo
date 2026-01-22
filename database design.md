# 大创 - 交通时序预测 - 数据库设计

就现在自己查找的资料，还**没法**给出具体的设计方案，但可以给些参考方案

## 数据库选择

> 这里参考了别人的项目（见微知路——基于多模态大模型驱动的道路状况综合识别系统）

1. 对于结构化数据，使用 MySQL
2. 对于图像与语义结果等非结构化数据，采用 MongoDB（仍需研究）

## 表结构设计

### 大语言模型问答相关

> 这里参考了别人的项目（见微知路——基于多模态大模型驱动的道路状况综合识别系统）

##### 待解决的问题
1. 如何记录与使用会话ID？（前后端相关）
2. 如何存储系统回答？（内容较长，可能需要特殊存储方式）
3. 如何存储图片？（非结构化数据）
4. 如何创建用户唯一标识（并不要紧，别忘了就行）

#### 查询历史表

| 字段名 | 数据类型 | 备注 |
|---|---|---|
| session_id | varchar(200) | 会话 ID |
| user_id | varchar(200) | 用户唯一标识 |
| time | timestamp | 对话时间 |
| question | varchar(500) | 用户提问 |
| answer | text | 系统回答 |
| image_hash | varchar(200) | 上传图片的哈希值 |

#### 用户信息表

| 字段名 | 数据类型 | 备注 |
| --- | --- | --- |
| user_id | varchar(200) | 用户唯一标识 |
| username | varchar(100) | 用户名 |
| email | varchar(100) | 用户邮箱 |
| phone | varchar(15) | 用户电话 |
| registered_at | timestamp | 注册时间 |
| last_login | timestamp | 最后登录时间 |

## 交通流量模型相关

> 这里参考了我们的项目申请书

#### RGB图像

#### 地感线圈特征提取

#### 文本语义特征

### STREETS 数据集

#### 摄像头表（camera）

|字段名|数据类型|备注|
|---|---|---|
|id|BIGINT|代理主键，自增|
|name|VARCHAR(255)|摄像头名字，如“IL 21 at IL 132 North-inbound”；唯一索引|
|latitude|DOUBLE|纬度|
|longitude|DOUBLE|经度|
|direction|ENUM('East','South','West','North')|摄像头朝向|

#### 交通流量表（traffic_counts）

|字段名|数据类型|备注|
|---|---|---|
|id|BIGINT|代理主键，自增|
|camera_id|BIGINT|外键，指向camera.id|
|ts|DATETIME|统计时间点|
|direction|ENUM('inbound','outbound')|驶入/驶出方向|
|vehicle_cnt|INT|对应方向的车流量|