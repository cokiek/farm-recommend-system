import pandas as pd
import numpy as np
from sklearn.cluster import KMeans
import matplotlib.pyplot as plt
import os  # 新增：用于检查文件路径

# 1. 读取数据（优化路径+编码+存在性检查）
file_path = r"D:\毕业设计及论文\.py\farm_data.csv"  # 原始字符串避免转义

# 检查文件是否存在
if not os.path.exists(file_path):
    print(f"错误：文件不存在，请检查路径！路径：{file_path}")
else:
    # 指定编码读取（优先试gbk，若仍报错可换gb2312/gb18030/utf-8-sig）
    try:
        data = pd.read_csv(file_path, encoding="gbk")
    except UnicodeDecodeError:
        try:
            data = pd.read_csv(file_path, encoding="gb2312")
        except UnicodeDecodeError:
            data = pd.read_csv(file_path, encoding="utf-8-sig")

    # ========== 关键修改：将打印列名放在此处 ==========
    print("DataFrame的所有列名：")
    print(data.columns.tolist())  # 以列表形式打印，方便核对
    print("="*50)  # 分隔线，方便看输出

    # 选取聚类特征列（排除非数值列）
    features = data[["土壤肥力", "土壤 pH 值", "年均降水量（mm）", "年均日照时长（h）"]]

    # 2. 数据标准化（避免量纲影响）
    from sklearn.preprocessing import StandardScaler
    scaler = StandardScaler()
    features_scaled = scaler.fit_transform(features)

    # 3. 基础K-Means聚类（分成2类）
    kmeans = KMeans(n_clusters=2, random_state=0, n_init='auto')  # 新增n_init='auto'避免警告
    data["聚类标签"] = kmeans.fit_predict(features_scaled)

    # 4. 输出结果
    print("聚类中心：\n", scaler.inverse_transform(kmeans.cluster_centers_))  # 还原标准化后的值
    print("\n耕地聚类结果：\n", data[["耕地编号", "聚类标签"]])

    # 5. 简单可视化（可选，验证分类效果）
    plt.rcParams["font.sans-serif"] = ["SimHei"]  # 解决中文显示问题
    plt.rcParams["axes.unicode_minus"] = False    # 解决负号显示问题
    plt.scatter(features_scaled[:,0], features_scaled[:,1], c=data["聚类标签"])
    plt.xlabel("土壤肥力（标准化）")
    plt.ylabel("土壤pH值（标准化）")
    plt.title("耕地聚类结果")
    plt.show()