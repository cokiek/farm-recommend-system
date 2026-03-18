"""
Random Forest Crop Recommendation Model
基于随机森林的作物推荐算法
"""
import sys
import json
import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestClassifier
from sklearn.preprocessing import StandardScaler
import warnings
warnings.filterwarnings('ignore')

def train_random_forest(data_json, crop_json=None):
    """
    训练随机森林模型进行作物推荐
    
    Args:
        data_json: 耕地特征数据JSON
        crop_json: 作物特征数据JSON（可选）
    
    Returns:
        JSON格式的推荐结果，包含预测和特征重要性
    """
    try:
        farm_data = json.loads(data_json)
        df = pd.DataFrame(farm_data)
        
        # 特征列
        features = ['soilFertility', 'soilPh', 'rainfall', 'sunshine', 
                    'nitrogen', 'phosphorus', 'potassium', 'avgTemperature']
        
        # 过滤有效特征
        valid_features = [f for f in features if f in df.columns]
        
        if not valid_features:
            return json.dumps({'error': 'No valid features found'}, ensure_ascii=False)
        
        # 处理缺失值
        X = df[valid_features].copy()
        X = X.fillna(X.mean())
        
        # 标准化
        scaler = StandardScaler()
        X_scaled = scaler.fit_transform(X)
        
        # 如果有clusterLabel，使用它作为标签；否则使用聚类标签
        if 'clusterLabel' in df.columns:
            labels = df['clusterLabel'].values
        else:
            # 使用KMeans进行聚类作为伪标签
            from sklearn.cluster import KMeans
            kmeans = KMeans(n_clusters=4, random_state=0, n_init=10)
            labels = kmeans.fit_predict(X_scaled)
        
        # 训练随机森林
        rf = RandomForestClassifier(n_estimators=100, max_depth=10, random_state=0, n_jobs=-1)
        rf.fit(X_scaled, labels)
        
        # 预测
        predictions = rf.predict(X_scaled)
        
        # 特征重要性
        importance = {}
        for i, feat in enumerate(valid_features):
            importance[feat] = round(float(rf.feature_importances_[i]), 4)
        
        # 为每个耕地生成推荐
        results = []
        for idx, row in df.iterrows():
            land_code = row.get('landCode', f'LAND_{idx}')
            
            # 获取预测类别
            pred_label = int(predictions[idx])
            
            # 获取该类别推荐的作物（根据聚类标签）
            recommend_crops = get_crops_for_cluster(pred_label, crop_json)
            
            # 计算各聚类的概率
            probs = rf.predict_proba(X_scaled[idx:idx+1])[0]
            cluster_probs = {}
            for i, p in enumerate(probs):
                cluster_probs[str(rf.classes_[i])] = round(float(p), 4)
            
            results.append({
                'landCode': land_code,
                'clusterLabel': pred_label,
                'clusterProbabilities': cluster_probs,
                'recommendedCrops': recommend_crops,
                'confidence': round(float(max(probs)), 4)
            })
        
        output = {
            'predictions': results,
            'featureImportance': importance,
            'modelInfo': {
                'algorithm': 'RandomForest',
                'n_estimators': 100,
                'max_depth': 10,
                'n_features': len(valid_features)
            }
        }
        
        return json.dumps(output, ensure_ascii=False)
        
    except Exception as e:
        return json.dumps({'error': str(e)}, ensure_ascii=False)


def get_crops_for_cluster(cluster_label, crop_json):
    """根据聚类标签获取推荐作物"""
    # 聚类到作物的映射（基于已有的数据）
    cluster_to_crops = {
        0: ['小麦', '鹰嘴豆', '扁豆', '橙子', '石榴', '黑豆'],
        1: ['水稻', '玉米', '棉花', '黄麻', '咖啡', '香蕉'],
        2: ['绿豆', '蛾豆', '木豆', '芸豆', '椰子', '苹果'],
        3: ['西瓜', '甜瓜', '木瓜', '葡萄', '芒果', '花生']
    }
    
    crops = cluster_to_crops.get(cluster_label, [])
    
    # 如果有作物数据，可以进一步筛选
    if crop_json:
        try:
            crop_data = json.loads(crop_json)
            crop_df = pd.DataFrame(crop_data)
            # 根据cluster_label筛选作物
            if 'adaptClusterLabel' in crop_df.columns:
                matching_crops = crop_df[crop_df['adaptClusterLabel'] == cluster_label]['cropName'].tolist()
                if matching_crops:
                    crops = matching_crops
        except:
            pass
    
    return crops


def predict_single_land(land_json, model_data=None):
    """
    对单个耕地进行预测推荐
    
    Args:
        land_json: 耕地特征JSON
        model_data: 预训练的模型数据（可选）
    
    Returns:
        JSON格式的单个推荐结果
    """
    try:
        land_data = json.loads(land_json)
        
        # 特征列
        features = ['soilFertility', 'soilPh', 'rainfall', 'sunshine', 
                    'nitrogen', 'phosphorus', 'potassium', 'avgTemperature']
        
        valid_features = [f for f in features if f in land_data.get(f) is not None]
        
        if len(valid_features) < 2:
            return json.dumps({'error': 'Insufficient features'}, ensure_ascii=False)
        
        # 准备特征向量
        X = []
        for f in features:
            X.append(land_data.get(f, 0))
        
        X = np.array(X).reshape(1, -1)
        
        # 标准化（使用之前训练的数据，这里简化处理）
        scaler = StandardScaler()
        X_scaled = scaler.fit_transform(X)
        
        # 训练模型
        from sklearn.cluster import KMeans
        kmeans = KMeans(n_clusters=4, random_state=0, n_init=10)
        
        # 使用历史数据作为训练集
        df = pd.DataFrame([land_data])
        X_train = df[valid_features].fillna(0).values
        X_train_scaled = scaler.fit_transform(X_train)
        kmeans.fit(X_train_scaled)
        
        # 预测
        pred_label = int(kmeans.predict(X_scaled)[0])
        
        # 计算到各聚类中心的距离
        distances = {}
        for i, center in enumerate(kmeans.cluster_centers_):
            dist = np.linalg.norm(X_scaled[0] - center)
            distances[str(i)] = round(float(dist), 4)
        
        # 获取推荐作物
        recommend_crops = get_crops_for_cluster(pred_label, None)
        
        output = {
            'landCode': land_data.get('landCode', 'UNKNOWN'),
            'recommendedCluster': pred_label,
            'clusterDistances': distances,
            'recommendedCrops': recommend_crops,
            'features': valid_features
        }
        
        return json.dumps(output, ensure_ascii=False)
        
    except Exception as e:
        return json.dumps({'error': str(e)}, ensure_ascii=False)


if __name__ == "__main__":
    # 支持两种模式
    if len(sys.argv) >= 2 and sys.argv[1] == '--stdin':
        # stdin模式: python random_forest.py --stdin [crop_json]
        data_json = sys.stdin.read()
        
        # 尝试读取第二个参数（作物数据）
        crop_json = None
        if len(sys.argv) >= 3:
            crop_json = sys.argv[2]
        
        output = train_random_forest(data_json, crop_json)
    elif len(sys.argv) >= 2:
        # 兼容模式: python random_forest.py <land_json> [crop_json]
        data_json = sys.argv[1]
        crop_json = sys.argv[2] if len(sys.argv) >= 3 else None
        output = train_random_forest(data_json, crop_json)
    else:
        print("[]")
        sys.exit(1)
    
    print(output)
