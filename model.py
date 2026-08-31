from sqlalchemy import Column, Integer, String, Text, ForeignKey, DateTime, Table, func
from sqlalchemy.dialects.postgresql import  TSVECTOR
from sqlalchemy import Date,Time, String
from database import Base
from sqlalchemy.orm import relationship
class Post(Base):
    __tablename__ = "posts"
    id = Column(Integer, primary_key=True)
    user_id = Column(Integer,ForeignKey("users.id"), nullable=False)
    title = Column(String, nullable=False)
    content = Column(Text, nullable=False)
    created_at= Column(DateTime(timezone= True), server_default=func.now())
    subspace_id= Column(Integer, ForeignKey("subspace.id"), nullable= True)
    user= relationship("User", back_populates="posts")
    subspace= relationship("Subspace", back_populates="posts")
    comments= relationship("Comment", back_populates="post")
    
subspace_followers= Table(
     "subspace_followers",
     Base.metadata,
     Column("subspace_id", Integer, ForeignKey("subspace.id")),
     Column("user_id", Integer, ForeignKey("users.id"))
    )
    
class User(Base):
    __tablename__="users"
    id = Column(Integer, primary_key=True, index=True)
    username = Column(String, unique=True, nullable=False)
    full_name = Column(String, nullable=False) 
    matric_id = Column(String, nullable= False, unique=True)
    session = Column(String(22), nullable=False)
    faculty = Column(String, nullable=False)
    department = Column(String, nullable=False)
    level = Column(String, nullable=False)
    email= Column(String, unique=True, index= True, nullable= True)
    joined_at= Column(DateTime(timezone=True), server_default=func.now())
    bio= Column(Text, nullable= True)
    profile_picture_url= Column(String, nullable= True)
    password= Column(String, nullable = False)
    posts= relationship("Post", back_populates="user")
    comments= relationship("Comment", back_populates="user")
    followed_subspaces= relationship("Subspace", back_populates="followers", secondary= subspace_followers)
    
class Subspace(Base):
    __tablename__="subspace"
    id = Column(Integer, index= True, primary_key= True)
    name = Column(String, unique= True,index= True, nullable= False)
    type= Column(String,nullable= False)
    parent_id= Column(Integer, ForeignKey("subspace.id"), nullable= True)
    description= Column(Text, nullable= True)
    created_at= Column(DateTime(timezone= True), server_default= func.now())
    parent= relationship("Subspace", remote_side=[id])
    posts= relationship("Post", back_populates="subspace")
    followers= relationship( "User", secondary= subspace_followers, back_populates= "followed_subspaces")
    
class Comment(Base):
    __tablename__="comments"
    id= Column(Integer, primary_key= True)
    post_id= Column(Integer, ForeignKey("posts.id"), nullable= False)
    user_id= Column(Integer, ForeignKey("users.id"), nullable= False)
    content= Column(Text, nullable= False)
    created_at= Column(DateTime(timezone= True), server_default= func.now())
    post= relationship("Post", back_populates="comments")
    user= relationship("User", back_populates="comments")