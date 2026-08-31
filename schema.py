from pydantic import BaseModel, EmailStr
from typing import Optional
class UserBase(BaseModel):
    username: str
    full_name: str
    matric_id: str
    faculty:str
    department: str
    session: str
    level: str
    email: str
    
class UserCreate(UserBase):
    password: str
    pass    
class UserOut(UserBase):
    id: int
    
    class Config:
        from_attributes= True
class CommentBase(BaseModel):
    content: str
    
class CommentCreate(CommentBase):
    post_id:int
    user_id: int
    
class CommentOut(CommentBase):
    id: int
    user: UserOut
    class Config:
        form_attributes= True
    
class PostBase(BaseModel):
    title:str
    content:str
    
class PostCreate(PostBase):
        user_id: int
        pass
            
class SubspaceBase(BaseModel):
    name: str
    type: str
    parent_id: int | None = None
    description: str | None = None           
    
class SubspaceCreate(SubspaceBase):
    pass

class SubspaceResponse(SubspaceBase):
    id: int
    class Config:
        from_attributes = True     
        orm_mode= True    

class SubspaceOut(BaseModel):
    id: int
    name: str
    class Config:
        form_attribute = True

class PostOut(PostBase):
        id: int
        user: UserOut
        subspace: Optional[SubspaceOut] = None
        comments: list[CommentOut]= []
        class Config:
            from_attributes= True 
    
class LoginRequest(BaseModel):
    identifier: str
    password: str