INSERT INTO domains (name, slug) VALUES ('Data Structures & Algorithms', 'dsa');

INSERT INTO concepts (domain_id, name, description, difficulty)
SELECT d.id, v.name, v.description, v.difficulty
FROM domains d
CROSS JOIN (VALUES
    ('Variables & Data Types',  'Primitive types, variables and how values are stored in memory.', 1),
    ('Control Flow',            'If/else, loops, break and continue: how programs make decisions.', 1),
    ('Functions & Recursion',   'Function calls, the call stack, base case versus recursive case.', 2),
    ('Arrays',                  'Contiguous memory, O(1) index access, O(n) insertion and deletion.', 1),
    ('Strings',                 'Character sequences, immutability and common string patterns.', 1),
    ('Linked Lists',            'Nodes and pointers, singly and doubly linked, O(1) insert at head.', 2),
    ('Stacks & Queues',         'LIFO and FIFO structures: undo, BFS, expression parsing.', 2),
    ('Hash Maps',               'Key-value storage, hash functions, collisions, O(1) average lookup.', 2),
    ('Sorting Algorithms',      'Bubble, merge and quick sort; time and space complexity.', 2),
    ('Binary Search',           'O(log n) search on sorted data and its common variants.', 2),
    ('Two Pointers',            'Left/right pointer technique for pairs, reversal and sliding windows.', 2),
    ('Trees & BST',             'Binary trees, the BST property, DFS traversals, height.', 3),
    ('Graphs & BFS/DFS',        'Adjacency lists, BFS with a queue, DFS, cycle detection.', 3),
    ('Dynamic Programming',     'Memoization versus tabulation, overlapping subproblems, optimal substructure.', 3),
    ('Heaps & Priority Queues', 'Min/max heaps, heapify, O(log n) insert and delete.', 3)
) AS v(name, description, difficulty)
WHERE d.slug = 'dsa';

INSERT INTO concept_prerequisites (concept_id, prerequisite_id)
SELECT c.id, p.id
FROM (VALUES
    ('Control Flow',            'Variables & Data Types'),
    ('Functions & Recursion',   'Control Flow'),
    ('Arrays',                  'Variables & Data Types'),
    ('Arrays',                  'Control Flow'),
    ('Strings',                 'Arrays'),
    ('Linked Lists',            'Arrays'),
    ('Linked Lists',            'Functions & Recursion'),
    ('Stacks & Queues',         'Arrays'),
    ('Stacks & Queues',         'Linked Lists'),
    ('Hash Maps',               'Arrays'),
    ('Sorting Algorithms',      'Arrays'),
    ('Sorting Algorithms',      'Functions & Recursion'),
    ('Binary Search',           'Arrays'),
    ('Binary Search',           'Sorting Algorithms'),
    ('Two Pointers',            'Arrays'),
    ('Two Pointers',            'Sorting Algorithms'),
    ('Trees & BST',             'Functions & Recursion'),
    ('Trees & BST',             'Stacks & Queues'),
    ('Graphs & BFS/DFS',        'Trees & BST'),
    ('Graphs & BFS/DFS',        'Hash Maps'),
    ('Graphs & BFS/DFS',        'Stacks & Queues'),
    ('Dynamic Programming',     'Functions & Recursion'),
    ('Dynamic Programming',     'Arrays'),
    ('Dynamic Programming',     'Hash Maps'),
    ('Heaps & Priority Queues', 'Trees & BST'),
    ('Heaps & Priority Queues', 'Sorting Algorithms')
) AS e(concept_name, prerequisite_name)
JOIN domains  d ON d.slug = 'dsa'
JOIN concepts c ON c.domain_id = d.id AND c.name = e.concept_name
JOIN concepts p ON p.domain_id = d.id AND p.name = e.prerequisite_name;