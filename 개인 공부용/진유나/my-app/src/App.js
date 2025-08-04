import React, { useState } from 'react';
import './App.css';

function App() {
  const [todos, setTodos] = useState([]);
  const [inputValue, setInputValue] = useState('');

  const handleChange = (e) => {
    setInputValue(e.target.value);
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (inputValue.trim() === '') return;
    setTodos([...todos, { text: inputValue, done: false }]);
    setInputValue('');
  };

  const toggleDone = (index) => {
    const newTodos = todos.map((todo, i) =>
      i === index ? { ...todo, done: !todo.done } : todo
    );
    setTodos(newTodos);
  };

  const deleteTodo = (index) => {
    setTodos(todos.filter((_, i) => i !== index));
  };

  return (
    <div className="App">  
      <h1>할 일 목록</h1>

      <form onSubmit={handleSubmit} className="todo-form">
        <input
          type="text"
          placeholder="할 일을 입력하세요"
          value={inputValue}
          onChange={handleChange}
          className="todo-input"
        />
        <button type="submit" className="todo-button">입력</button>
      </form>

      <ul className="todo-list">
        {todos.map((todo, index) => (
          <li key={index} className="todo-item">
            <label>
              <input
                type="checkbox"
                checked={todo.done}
                onChange={() => toggleDone(index)}
              />
              <span className={todo.done ? 'done' : ''}>{todo.text}</span>
            </label>
            <button onClick={() => deleteTodo(index)} className="delete-button">
              삭제
            </button>
          </li>
        ))}
      </ul>
    </div>
  );
}

export default App;
