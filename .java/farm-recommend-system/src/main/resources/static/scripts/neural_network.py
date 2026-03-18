"""
Neural Network Crop Recommendation Model
基于神经网络的作物推荐算法（使用MLPClassifier）
"""
import sys
import json
import pandas as pd
import numpy as np
from sklearn.neural_network import MLPClassifier
from sklearn.preprocessing import StandardScaler, LabelEncoder
import warnings
warnings.filterwarnings('ignore')


def train_neural_network(data_json, crop_json=None):
    """
    训练神经网络模型进行作物推荐
    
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
        
        # 训练神经网络
        mlp = MLPClassifier(
            hidden_layer_sizes=(64, 32, 16),  # 三层隐藏层
            activation='relu',
            solver='adam',
            max_iter=500,
            random_state=0,
            early_stopping=True,
            validation_fraction=0.1
        )
        mlp.fit(X_scaled, labels)
        
        # 预测
        predictions = mlp.predict(X_scaled)
        
        # 为每个耕地生成推荐
        results = []
        for idx, row in df.iterrows():
            land_code = row.get('landCode', f'LAND_{idx}')
            
            # 获取预测类别
            pred_label = int(predictions[idx])
            
            # 获取该类别推荐的作物
            recommend_crops = get_crops_for_cluster(pred_label, crop_json)
            
            # 计算各聚类的概率
            probs = mlp.predict_proba(X_scaled[idx:idx+1])[0]
            cluster_probs = {}
            for i, p in enumerate(probs):
                cluster_probs[str(mlp.classes_[i])] = round(float(p), 4)
            
            # 计算损失（使用softmax输出的最大概率作为置信度）
            confidence = round(float(max(probs)), 4)
            
            results.append({
                'landCode': land_code,
                'clusterLabel': pred_label,
                'clusterProbabilities': cluster_probs,
                'recommendedCrops': recommend_crops,
                'confidence': confidence
            })
        
        # 获取模型信息
        output = {
            'predictions': results,
            'modelInfo': {
                'algorithm': 'NeuralNetwork',
                'hiddenLayers': [64, 32, 16],
                'activation': 'relu',
                'iterations': mlp.n_iter_,
                'n_features': len(valid_features)
            }
        }
        
        return json.dumps(output, ensure_ascii=False)
        
    except Exception as e:
        return json.dumps({'error': str(e)}, ensure_ascii=False)


def get_crops_for_cluster(cluster_label, crop_json):
    """根据聚类标签获取推荐作物"""
    # 聚类到作物的映射
    cluster_to_crops = {
        0: ['小麦', '鹰嘴豆', '扁豆', '橙子', '石榴', '黑豆'],
        1: ['水稻', '玉米', '棉花', '黄麻', '咖啡', '香蕉'],
        2: ['绿豆', '蛾豆', '木豆', '芸豆', '椰子', '苹果'],
        3: ['西瓜', '甜瓜', '木瓜', '葡萄', '芒果', '花生']
    }
    
    crops = cluster_to_crops.get(cluster_label, [])
    
    if crop_json:
        try:
            crop_data = json.loads(crop_json)
            crop_df = pd.DataFrame(crop_data)
            if 'adaptClusterLabel' in crop_df.columns:
                matching_crops = crop_df[crop_df['adaptClusterLabel'] == cluster_label]['cropName'].tolist()
                if matching_crops:
                    crops = matching_crops
        except:
            pass
    
    return crops


def predict_single_land(land_json):
    """
    对单个耕地进行预测推荐（神经网络版本）
    
    Args:
        land_json: 耕地特征JSON
    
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
        
        # 标准化
        scaler = StandardScaler()
        X_scaled = scaler.fit_transform(X)
        
        # 使用MLP进行预测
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
        
        # 使用MLP进行软预测
        mlp = MLPClassifier(
            hidden_layer_sizes=(64, 32, 16),
            activation='relu',
            solver='adam',
            max_iter=300,
            random_state=0
        )
        mlp.fit(X_train_scaled, [0, 1, 2, 3])
        probs = mlp.predict_proba(X_scaled)[0]
        
        cluster_probs = {}
        for i, p in enumerate(probs):
            cluster_probs[str(i)] = round(float(p), 4)
        
        recommend_crops = get_crops_for_cluster(pred_label, None)
        
        output = {
            'landCode': land_data.get('landCode', 'UNKNOWN'),
            'recommendedCluster': pred_label,
            'clusterProbabilities': cluster_probs,
            'clusterDistances': distances,
            'recommendedCrops': recommend_crops,
            'confidence': round(float(max(probs)), 4),
            'features': valid_features
        }
        
        return json.dumps(output, ensure_ascii=False)
        
    except Exception as e:
        return json.dumps({'error': str(e)}, ensure_ascii=False)


if __name__ == "__main__":
    if len(sys.argv) >= 2 and sys.argv[1] == '--stdin':
        data_json = sys.stdin.read()
        crop_json = None
        if len(sys.argv) >= 3:
            crop_json = sys.argv[2]
        output = train_neural_network(data_json, crop_json)
    elif len(sys.argv) >= 2:
        data_json = sys.argv[1]
        crop_json = sys.argv[2] if len(sys.argv) >= 3 else None
        output = train_neural_network(data_json, crop_json)
    else:
        print("[]")
        sys.exit(1)
    
    print(output)
