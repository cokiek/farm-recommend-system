"""
特征重要性分析脚本
使用随机森林计算各特征的重要性
"""
import sys
import json
import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestClassifier
from sklearn.preprocessing import StandardScaler
from sklearn.model_selection import cross_val_score
import warnings
warnings.filterwarnings('ignore')


def analyze_feature_importance(data_json):
    """
    分析特征重要性
    
    Args:
        data_json: 耕地特征数据JSON
    
    Returns:
        JSON格式的特征重要性分析结果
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
        
        # 准备特征矩阵
        X = df[valid_features].copy()
        X = X.fillna(X.mean())
        
        # 准备标签
        if 'clusterLabel' in df.columns:
            y = df['clusterLabel'].values
        else:
            # 使用KMeans聚类生成标签
            from sklearn.cluster import KMeans
            scaler = StandardScaler()
            X_scaled = scaler.fit_transform(X)
            kmeans = KMeans(n_clusters=4, random_state=0, n_init=10)
            y = kmeans.fit_predict(X_scaled)
        
        # 训练随机森林
        rf = RandomForestClassifier(n_estimators=100, max_depth=10, random_state=0, n_jobs=-1)
        rf.fit(X, y)
        
        # 获取特征重要性
        importance = {}
        for i, feat in enumerate(valid_features):
            importance[feat] = round(float(rf.feature_importances_[i]), 4)
        
        # 排序
        sorted_importance = sorted(importance.items(), key=lambda x: x[1], reverse=True)
        
        # 构建排名结果
        importance_list = []
        for rank, (feat, imp) in enumerate(sorted_importance, 1):
            importance_list.append({
                'feature': feat,
                'importance': imp,
                'rank': rank,
                'percentage': round(imp * 100, 2)
            })
        
        # 交叉验证评估
        cv_scores = cross_val_score(rf, X, y, cv=5)
        
        # 计算特征之间的相关性
        correlation_matrix = X.corr().to_dict()
        
        # 构建结果
        result = {
            'featureImportance': importance_list,
            'modelInfo': {
                'algorithm': 'RandomForest',
                'n_estimators': 100,
                'max_depth': 10,
                'crossValScore': round(cv_scores.mean(), 4),
                'crossValStd': round(cv_scores.std(), 4)
            },
            'correlationMatrix': correlation_matrix,
            'summary': {
                'totalFeatures': len(valid_features),
                'mostImportantFeature': sorted_importance[0][0] if sorted_importance else None,
                'leastImportantFeature': sorted_importance[-1][0] if sorted_importance else None,
                'importanceVariance': round(np.var([imp for _, imp in sorted_importance]), 6)
            }
        }
        
        return json.dumps(result, ensure_ascii=False)
        
    except Exception as e:
        return json.dumps({'error': str(e)}, ensure_ascii=False)


def analyze_feature_selection(data_json, threshold=0.05):
    """
    基于重要性的特征选择
    
    Args:
        data_json: 耕地特征数据JSON
        threshold: 重要性阈值
    
    Returns:
        JSON格式的特征选择结果
    """
    try:
        farm_data = json.loads(data_json)
        df = pd.DataFrame(farm_data)
        
        features = ['soilFertility', 'soilPh', 'rainfall', 'sunshine', 
                    'nitrogen', 'phosphorus', 'potassium', 'avgTemperature']
        
        valid_features = [f for f in features if f in df.columns]
        
        if not valid_features:
            return json.dumps({'error': 'No valid features found'}, ensure_ascii=False)
        
        X = df[valid_features].copy()
        X = X.fillna(X.mean())
        
        if 'clusterLabel' in df.columns:
            y = df['clusterLabel'].values
        else:
            from sklearn.cluster import KMeans
            scaler = StandardScaler()
            X_scaled = scaler.fit_transform(X)
            kmeans = KMeans(n_clusters=4, random_state=0, n_init=10)
            y = kmeans.fit_predict(X_scaled)
        
        # 训练随机森林获取重要性
        rf = RandomForestClassifier(n_estimators=100, max_depth=10, random_state=0, n_jobs=-1)
        rf.fit(X, y)
        
        # 选择重要特征
        selected_features = []
        removed_features = []
        
        for i, feat in enumerate(valid_features):
            if rf.feature_importances_[i] >= threshold:
                selected_features.append({
                    'feature': feat,
                    'importance': round(float(rf.feature_importances_[i]), 4)
                })
            else:
                removed_features.append({
                    'feature': feat,
                    'importance': round(float(rf.feature_importances_[i]), 4)
                })
        
        # 使用全部特征和选择后特征分别训练，比较性能
        from sklearn.model_selection import cross_val_score
        
        X_selected = X[selected_features] if selected_features else X
        
        scores_full = cross_val_score(rf, X, y, cv=5)
        rf_selected = RandomForestClassifier(n_estimators=100, max_depth=10, random_state=0, n_jobs=-1)
        scores_selected = cross_val_score(rf_selected, X_selected, y, cv=5)
        
        result = {
            'threshold': threshold,
            'selectedFeatures': selected_features,
            'removedFeatures': removed_features,
            'performanceComparison': {
                'fullFeatures': {
                    'count': len(valid_features),
                    'accuracy': round(scores_full.mean(), 4),
                    'std': round(scores_full.std(), 4)
                },
                'selectedFeatures': {
                    'count': len(selected_features),
                    'accuracy': round(scores_selected.mean(), 4),
                    'std': round(scores_selected.std(), 4)
                }
            },
            'recommendation': '选择更多特征' if scores_full.mean() > scores_selected.mean() else '可减少特征'
        }
        
        return json.dumps(result, ensure_ascii=False)
        
    except Exception as e:
        return json.dumps({'error': str(e)}, ensure_ascii=False)


def analyze_feature_interaction(data_json):
    """
    分析特征交互作用
    
    Args:
        data_json: 耕地特征数据JSON
    
    Returns:
        JSON格式的特征交互分析结果
    """
    try:
        farm_data = json.loads(data_json)
        df = pd.DataFrame(farm_data)
        
        features = ['soilFertility', 'soilPh', 'rainfall', 'sunshine', 
                    'nitrogen', 'phosphorus', 'potassium', 'avgTemperature']
        
        valid_features = [f for f in features if f in df.columns]
        
        if not valid_features:
            return json.dumps({'error': 'No valid features found'}, ensure_ascii=False)
        
        X = df[valid_features].copy()
        X = X.fillna(X.mean())
        
        if 'clusterLabel' in df.columns:
            y = df['clusterLabel'].values
        else:
            from sklearn.cluster import KMeans
            scaler = StandardScaler()
            X_scaled = scaler.fit_transform(X)
            kmeans = KMeans(n_clusters=4, random_state=0, n_init=10)
            y = kmeans.fit_predict(X_scaled)
        
        # 计算特征之间的互信息
        from sklearn.feature_selection import mutual_info_classif
        
        mi_scores = mutual_info_classif(X, y, random_state=0)
        
        # 计算特征对的交互作用
        interactions = []
        for i in range(len(valid_features)):
            for j in range(i + 1, len(valid_features)):
                # 创建交互特征
                X_interaction = X.copy()
                X_interaction[f'{valid_features[i]}_x_{valid_features[j]}'] = \
                    X[valid_features[i]] * X[valid_features[j]]
                
                # 计算包含交互特征后的MI值
                mi_with_interaction = mutual_info_classif(X_interaction, y, random_state=0)
                
                # 交互作用的增益
                original_mi = mi_scores[i] + mi_scores[j]
                interaction_gain = mi_with_interaction[-1] - original_mi * 0.1
                
                interactions.append({
                    'feature1': valid_features[i],
                    'feature2': valid_features[j],
                    'originalMI': round(mi_scores[i] + mi_scores[j], 4),
                    'interactionGain': round(interaction_gain, 4),
                    'hasInteraction': interaction_gain > 0.01
                })
        
        # 按交互作用强度排序
        interactions = sorted(interactions, key=lambda x: x['interactionGain'], reverse=True)
        
        result = {
            'featureMutualInfo': [
                {'feature': valid_features[i], 'mutualInfo': round(float(mi_scores[i]), 4)}
                for i in range(len(valid_features))
            ],
            'topInteractions': interactions[:10],
            'totalInteractions': len(interactions)
        }
        
        return json.dumps(result, ensure_ascii=False)
        
    except Exception as e:
        return json.dumps({'error': str(e)}, ensure_ascii=False)


if __name__ == "__main__":
    # 读取输入数据
    data_json = sys.stdin.read()
    
    if not data_json:
        # 如果没有 stdin 数据，尝试读取命令行参数
        if len(sys.argv) >= 2:
            command = sys.argv[1]
            if command == "importance":
                # 从文件读取数据
                try:
                    with open('temp_data.json', 'r') as f:
                        data_json = f.read()
                    output = analyze_feature_importance(data_json)
                except:
                    output = json.dumps({'error': 'No data provided'}, ensure_ascii=False)
            elif command == "selection":
                threshold = float(sys.argv[2]) if len(sys.argv) > 2 else 0.05
                try:
                    with open('temp_data.json', 'r') as f:
                        data_json = f.read()
                    output = analyze_feature_selection(data_json, threshold)
                except:
                    output = json.dumps({'error': 'No data provided'}, ensure_ascii=False)
            elif command == "interaction":
                try:
                    with open('temp_data.json', 'r') as f:
                        data_json = f.read()
                    output = analyze_feature_interaction(data_json)
                except:
                    output = json.dumps({'error': 'No data provided'}, ensure_ascii=False)
            else:
                output = analyze_feature_importance(data_json)
        else:
            output = json.dumps({'error': 'No data provided'}, ensure_ascii=False)
    else:
        output = analyze_feature_importance(data_json)
    
    print(output)