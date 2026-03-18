import sys
import json
import pandas as pd
import numpy as np
from sklearn.cluster import KMeans
from sklearn.preprocessing import StandardScaler

def cluster_farm_land(data_json, n_clusters=2):
    # 解析Java传入的JSON数据
    farm_data = json.loads(data_json)
    df = pd.DataFrame(farm_data)
    
    # 基础特征列（必须存在）
    base_features = ['soilFertility', 'soilPh', 'rainfall', 'sunshine']
    # 扩展特征列（可选，可能为None）
    extra_features = ['nitrogen', 'phosphorus', 'potassium', 'avgTemperature']
    
    # 动态选择可用特征
    all_features = base_features.copy()
    for feat in extra_features:
        if feat in df.columns and df[feat].notna().any():
            all_features.append(feat)
    
    # 提取特征矩阵并处理缺失值
    features = df[all_features].copy()
    features = features.fillna(features.mean())
    
    # 标准化处理（因为新增字段量纲差异大）
    scaler = StandardScaler()
    features_scaled = scaler.fit_transform(features)

    n_samples = len(df)
    n_clusters_actual = min(int(n_clusters), max(1, n_samples))  # 样本数不足时降低聚类数，保证新耕地也能聚类
    kmeans = KMeans(n_clusters=n_clusters_actual, random_state=0, n_init=10)
    df['clusterLabel'] = kmeans.fit_predict(features_scaled)
    
    # 构造返回结果（包含聚类标签和聚类中心）
    result = df[['landCode', 'clusterLabel']].to_dict('records')
    
    # 添加聚类中心信息（反标准化回原始尺度）
    centers = scaler.inverse_transform(kmeans.cluster_centers_)
    centers_list = []
    for i, center in enumerate(centers):
        center_dict = {'clusterLabel': i}
        for j, feat in enumerate(all_features):
            center_dict[feat] = round(float(center[j]), 2)
        centers_list.append(center_dict)
    
    output = {
        'clusters': result,
        'centers': centers_list,
        'features': all_features
    }
    
    return json.dumps(output, ensure_ascii=False)

if __name__ == "__main__":
    # 支持两种模式：
    # 模式1（推荐）：--stdin 模式，从stdin读取JSON数据，避免命令行长度限制
    #   python kmeans_farm.py --stdin 4
    # 模式2（兼容）：命令行参数模式
    #   python kmeans_farm.py <json_data> [n_clusters]
    if len(sys.argv) >= 2 and sys.argv[1] == '--stdin':
        data_json = sys.stdin.read()
        n_clusters = sys.argv[2] if len(sys.argv) >= 3 else 4
        output = cluster_farm_land(data_json, n_clusters)
    elif len(sys.argv) >= 3:
        data_json = sys.argv[1]
        n_clusters = sys.argv[2]
        output = cluster_farm_land(data_json, n_clusters)
    elif len(sys.argv) >= 2:
        data_json = sys.argv[1]
        output = cluster_farm_land(data_json)
    else:
        print("[]")
        sys.exit(1)
    print(output)
