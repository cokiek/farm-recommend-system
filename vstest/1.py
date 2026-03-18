import numpy as np
from sklearn.cluster import KMeans

# 模拟5块耕地的特征数据：[肥力（0-10）, pH值（4-9）]
farm_data = np.array([[8.5, 6.5], [3.2, 5.0], [9.0, 6.8], [2.8, 4.9], [7.9, 6.2]])
# 构建K-Means模型，分为2类（高肥力/低肥力）
kmeans = KMeans(n_clusters=2, random_state=0).fit(farm_data)
# 输出聚类结果（每块耕地的类别标签）
print("耕地聚类结果：", kmeans.labels_)
print("聚类中心：", kmeans.cluster_centers_)