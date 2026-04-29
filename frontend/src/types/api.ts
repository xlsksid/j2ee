export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

export interface PageResult<T> {
  total: number;
  page: number;
  size: number;
  records: T[];
}

export interface UserVO {
  id: number;
  username: string;
  email?: string;
  nickname?: string;
  avatarUrl?: string;
  role: string;
  status?: boolean;
  createTime?: string;
}

export interface LoginResponseVO {
  token: string;
  expiresAt: number;
  user: UserVO;
}

export interface CategoryVO {
  id: number;
  name: string;
  description?: string;
  sort?: number;
  postCount?: number;
}

export interface TagVO {
  id: number;
  name: string;
  postCount?: number;
}

export interface PostVO {
  id: number;
  title: string;
  summary?: string;
  coverUrl?: string;
  categoryId?: number;
  categoryName?: string;
  authorId?: number;
  authorName?: string;
  viewCount?: number;
  likeCount?: number;
  commentCount?: number;
  tagIds?: number[];
  tagNames?: string[];
  createTime?: string;
  updateTime?: string;
}

export interface PostDetailVO extends PostVO {
  content: string;
  liked?: boolean;
}

export interface CommentVO {
  id: number;
  postId: number;
  parentId?: number | null;
  replyUserId?: number | null;
  content: string;
  user?: UserVO;
  replyUser?: UserVO | null;
  createTime?: string;
  children?: CommentVO[];
}

export interface DashboardVO {
  userCount: number;
  postCount: number;
  commentCount: number;
  categoryCount: number;
  tagCount: number;
  latestPosts: PostVO[];
  hotPosts: PostVO[];
}

export interface UploadVO {
  fileName: string;
  originalName: string;
  url: string;
}
