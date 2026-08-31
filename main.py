from fastapi import FastAPI, Depends, WebSocket, WebSocketDisconnect, Query
from fastapi.middleware.cors import CORSMiddleware
from sqlalchemy.orm import Session, joinedload
from sqlalchemy import or_
from typing import List, Optional
import model, schema, database
import asyncio
from fastapi.exceptions import HTTPException
from schema import SubspaceCreate, SubspaceResponse
from database import Base, engine, get_db
from auth_routes import router as auth_router
Base.metadata.create_all(bind=engine)
app = FastAPI()

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:5175"],  # Vite runs here
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


app.include_router(auth_router, prefix = "/auth", tags = ["Authentication"])
@app.get ("/search-posts", response_model= List[schema.PostOut])
def search_posts(q : str = Query(..., min_length=1, description= "search query" ),
                 limit: int = Query(10, ge=1, le=100),
                 offset: int = Query(0, ge=0),
                 db: Session = Depends(get_db)
                 ): 
        query = db.query(model.Post).filter(
        or_(
                model.Post.title.ilike(f"%{q}%"),
                model.Post.content.ilike(f"%{q}%"),
        )
        )
        return query.offset(offset).limit(limit).all()

class ConnectionManager:
        def __init__(self):
                self.active_connections: List[WebSocket]= []
        
        async def connect(self, websocket: WebSocket):
                await websocket.accept()
                self.active_connections.append(websocket)      
                
        def disconnect(self, websocket):
                self.active_connections.remove(websocket)
        async def broadcast(self, message: dict):
                for connection in self.active_connections:     
                        await connection.send_json(message)       
manager = ConnectionManager()                              
@app.get("/")
def read_root():
        return {"message":"BenTalk backend is alive!"}
    
@app.get("/posts", response_model= List[schema.PostOut])
def get_posts(db: Session= Depends(get_db)):
        posts= db.query(model.Post).options(
                joinedload(model.Post.user),
                joinedload(model.Post.subspace),
                joinedload(model.Post.comments).joinedload(model.Comment.user)
        ).all()
        return posts

@app.post("/posts", response_model= schema.PostOut)
async def create_post(post: schema.PostCreate,db: Session = Depends(get_db)):
        db_user= db.query(model.User).filter(model.User.id == post.user_id).first()
        if not db_user:
                raise HTTPException(status_code=400, detail="User does not exist")
        db_post= model.Post(
                title= post.title,
                content= post.content,
                user_id= post.user_id,
        )
        db.add(db_post)
        db.commit()
        db.refresh(db_post)
        
        await manager.broadcast({
        "event": "new_post",
        "data": schema.PostOut.from_orm(db_post).dict()
    })
     
        return db_post

@app.websocket("/ws")
async def websocket_endpoint(websocket: WebSocket):
        await manager.connect(websocket)
        try:
                while True:
                  await websocket.receive_text()
                  pass
        except WebSocketDisconnect:
                manager.disconnect(websocket)
                 
@app.get("/users", response_model= List[schema.UserOut])        
def get_users(db: Session = Depends(get_db)):
 return db.query(model.User).all()
         
@app.post("/users", response_model= schema.UserOut)
def create_user(user: schema.UserCreate, db: Session = Depends(get_db)):
        db_user= model.User(**user.dict())
        db.add(db_user)                    
        db.commit()
        db.refresh(db_user)
        return db_user

@app.get("/subspace", response_model= List[SubspaceResponse])
def get_subspaces(db: Session = Depends(get_db)):
        return db.query(model.Subspace).all()

@app.post("/subspace", response_model= SubspaceResponse)
def create_subspace(subspace: SubspaceCreate, db: Session= Depends(get_db)):
                new_subspace= model.Subspace(
                        name= subspace.name,
                        type= subspace.type,
                        parent_id= subspace.parent_id,
                        description= subspace.description
                )
                db.add(new_subspace)
                db.commit()
                db.refresh(new_subspace)
                return new_subspace
        
@app.get("/posts/{post_id}/comments", response_model=List[schema.CommentOut])
def get_comments(post_id: int, db: Session = Depends(get_db)):
    comments = (
        db.query(model.Comment)
        .filter(model.Comment.post_id == post_id)
        .options(joinedload(model.Comment.user))
        .all()
    )
    return comments


@app.post("/posts/{post_id}/comments", response_model=schema.CommentOut)
async def create_comment(
    post_id: int, comment: schema.CommentCreate, db: Session = Depends(get_db)
):
    db_post = db.query(model.Post).filter(model.Post.id == post_id).first()
    if not db_post:
        raise HTTPException(status_code=404, detail="Post not found")

    db_user = db.query(model.User).filter(model.User.id == comment.user_id).first()
    if not db_user:
        raise HTTPException(status_code=404, detail="User not found")

    db_comment = model.Comment(
        post_id=post_id, user_id=comment.user_id, content=comment.content
    )
    db.add(db_comment)
    db.commit()
    db.refresh(db_comment)
    await manager.broadcast({
                             "event": "new comment",
                             "data":schema.CommentOut.from_orm(db_comment).dict})

    return db_comment