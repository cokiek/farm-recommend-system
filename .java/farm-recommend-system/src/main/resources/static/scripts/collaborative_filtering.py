"""
Collaborative Filtering Recommendation Model
基于用户的协同过滤推荐算法
"""
import sys
import json
import pandas as pd
import numpy as np
from sklearn.metrics.pairwise import cosine_similarity
from collections import defaultdict
import warnings
warnings.filterwarnings('ignore')


class UserBasedCF:
    """基于用户的协同过滤推荐器"""
    
    def __init__(self, n_similar_users=5):
        self.n_similar_users = n_similar_users
        self.user_similarity = None
        self.user_item_matrix = None
        self.user_ids = []
        self.crop_ids = []
    
    def fit(self, behaviors):
        """
        训练模型，构建用户-作物交互矩阵
        
        Args:
            behaviors: 用户行为数据列表，每项包含 user_id, crop_id, behavior_type, weight
        """
        if not behaviors:
            return
        
        df = pd.DataFrame(behaviors)
        
        # 获取所有用户和作物
        self.user_ids = sorted(df['user_id'].unique())
        self.crop_ids = sorted(df['crop_id'].unique())
        
        # 构建用户-作物评分矩阵（聚合所有行为）
        user_item_data = df.groupby(['user_id', 'crop_id'])['weight'].sum().reset_index()
        
        # 创建用户-作物矩阵
        self.user_item_matrix = pd.pivot_table(
            user_item_data,
            index='user_id',
            columns='crop_id',
            values='weight',
            fill_value=0
        )
        
        # 确保所有用户和作物都在矩阵中
        for uid in self.user_ids:
            if uid not in self.user_item_matrix.index:
                self.user_item_matrix.loc[uid] = 0
        for cid in self.crop_ids:
            if cid not in self.user_item_matrix.columns:
                self.user_item_matrix[cid] = 0
        
        self.user_item_matrix = self.user_item_matrix.reindex(
            index=self.user_ids,
            columns=self.crop_ids,
            fill_value=0
        )
        
        # 计算用户相似度矩阵（余弦相似度）
        self.user_similarity = cosine_similarity(self.user_item_matrix)
        self.user_similarity = pd.DataFrame(
            self.user_similarity,
            index=self.user_ids,
            columns=self.user_ids
        )
    
    def get_similar_users(self, user_id, n=None):
        """获取与指定用户最相似的n个用户"""
        if n is None:
            n = self.n_similar_users
        
        if user_id not in self.user_similarity.index:
            return []
        
        # 获取该用户与其他用户的相似度
        similarities = self.user_similarity[user_id].copy()
        similarities = similarities.drop(user_id)  # 排除自己
        
        # 排序并返回top n
        top_similar = similarities.nlargest(n)
        
        return [
            {'user_id': uid, 'similarity': round(float(sim), 4)}
            for uid, sim in top_similar.items()
        ]
    
    def recommend_for_user(self, user_id, n_recommendations=5, exclude_crops=None):
        """
        为指定用户推荐作物
        
        Args:
            user_id: 用户ID
            n_recommendations: 推荐数量
            exclude_crops: 排除的作物ID列表
        
        Returns:
            推荐作物列表，每项包含 crop_id, score, reason
        """
        if exclude_crops is None:
            exclude_crops = []
        
        if user_id not in self.user_item_matrix.index:
            # 新用户，没有历史行为，返回空推荐
            return []
        
        # 获取相似用户
        similar_users = self.get_similar_users(user_id)
        
        if not similar_users:
            return []
        
        # 计算每个作物的推荐分数
        crop_scores = defaultdict(float)
        
        for similar_user in similar_users:
            sim_uid = similar_user['user_id']
            similarity = similar_user['similarity']
            
            # 获取相似用户评分过的作物
            user_ratings = self.user_item_matrix.loc[sim_uid]
            
            for crop_id, rating in user_ratings.items():
                if crop_id in exclude_crops:
                    continue
                if crop_id not in self.user_item_matrix.columns:
                    continue
                    
                # 加权评分
                crop_scores[crop_id] += similarity * rating
        
        # 排序并返回top n
        sorted_crops = sorted(crop_scores.items(), key=lambda x: x[1], reverse=True)
        
        recommendations = []
        for crop_id, score in sorted_crops[:n_recommendations]:
            recommendations.append({
                'crop_id': int(crop_id),
                'score': round(float(score), 4),
                'reason': f'与{len(similar_users)}位相似用户的共同偏好'
            })
        
        return recommendations
    
    def get_user_profile(self, user_id):
        """获取用户画像（用户偏好的作物类别）"""
        if user_id not in self.user_item_matrix.index:
            return {'topCrops': [], 'totalInteractions': 0}
        
        user_ratings = self.user_item_matrix.loc[user_id]
        
        # 获取评分最高的作物
        top_crops = user_ratings.nlargest(10)
        
        return {
            'topCrops': [
                {'crop_id': int(cid), 'score': float(score)}
                for cid, score in top_crops.items() if score > 0
            ],
            'totalInteractions': int(user_ratings.sum()),
            'uniqueCrops': int((user_ratings > 0).sum())
        }


def train_cf_model(behavior_json):
    """
    训练协同过滤模型
    
    Args:
        behavior_json: 用户行为数据JSON数组
    
    Returns:
        JSON格式的训练结果
    """
    try:
        behaviors = json.loads(behavior_json)
        
        if not behaviors:
            return json.dumps({
                'modelInfo': {'algorithm': 'UserBasedCF', 'status': 'No data'},
                'message': 'No behavior data provided'
            }, ensure_ascii=False)
        
        # 训练模型
        cf = UserBasedCF(n_similar_users=5)
        cf.fit(behaviors)
        
        # 构建统计信息
        stats = {
            'totalUsers': len(cf.user_ids),
            'totalCrops': len(cf.crop_ids),
            'totalInteractions': int(cf.user_item_matrix.sum().sum()) if cf.user_item_matrix is not None else 0
        }
        
        output = {
            'modelInfo': {
                'algorithm': 'UserBasedCF',
                'nSimilarUsers': 5,
                'status': 'Trained'
            },
            'statistics': stats
        }
        
        return json.dumps(output, ensure_ascii=False)
        
    except Exception as e:
        return json.dumps({'error': str(e)}, ensure_ascii=False)


def get_recommendations(user_id, behavior_json, n_recommendations=5):
    """
    获取推荐结果
    
    Args:
        user_id: 目标用户ID
        behavior_json: 用户行为数据JSON
        n_recommendations: 推荐数量
    
    Returns:
        JSON格式的推荐结果
    """
    try:
        behaviors = json.loads(behavior_json)
        
        # 训练模型
        cf = UserBasedCF(n_similar_users=5)
        cf.fit(behaviors)
        
        # 获取推荐
        recommendations = cf.recommend_for_user(user_id, n_recommendations)
        
        # 获取用户画像
        user_profile = cf.get_user_profile(user_id)
        
        # 获取相似用户
        similar_users = cf.get_similar_users(user_id)
        
        output = {
            'userId': user_id,
            'recommendations': recommendations,
            'similarUsers': similar_users[:5],
            'userProfile': user_profile
        }
        
        return json.dumps(output, ensure_ascii=False)
        
    except Exception as e:
        return json.dumps({'error': str(e)}, ensure_ascii=False)


def compute_all_similarities(behavior_json):
    """
    计算所有用户之间的相似度
    
    Args:
        behavior_json: 用户行为数据JSON
    
    Returns:
        JSON格式的相似度矩阵
    """
    try:
        behaviors = json.loads(behavior_json)
        
        cf = UserBasedCF(n_similar_users=10)
        cf.fit(behaviors)
        
        # 返回相似度矩阵（仅上三角）
        similarities = []
        for i, uid1 in enumerate(cf.user_ids):
            for j, uid2 in enumerate(cf.user_ids):
                if i < j:
                    sim = float(cf.user_similarity.loc[uid1, uid2])
                    similarities.append({
                        'userId1': uid1,
                        'userId2': uid2,
                        'similarity': round(sim, 4)
                    })
        
        output = {
            'similarities': similarities,
            'totalUsers': len(cf.user_ids)
        }
        
        return json.dumps(output, ensure_ascii=False)
        
    except Exception as e:
        return json.dumps({'error': str(e)}, ensure_ascii=False)


if __name__ == "__main__":
    if len(sys.argv) >= 3:
        command = sys.argv[1]
        
        if command == 'train':
            data_json = sys.stdin.read()
            output = train_cf_model(data_json)
        elif command == 'recommend':
            user_id = int(sys.argv[2])
            data_json = sys.stdin.read()
            output = get_recommendations(user_id, data_json)
        elif command == 'similarity':
            data_json = sys.stdin.read()
            output = compute_all_similarities(data_json)
        else:
            output = json.dumps({'error': 'Unknown command'}, ensure_ascii=False)
    else:
        print("[]")
        sys.exit(1)
    
    print(output)
