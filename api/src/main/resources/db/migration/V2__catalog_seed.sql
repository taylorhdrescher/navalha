-- Catálogo inicial: barbeiros e serviços da Navalha (dados fictícios).

INSERT INTO barber (name, bio) VALUES
    ('Rafael Costa',  'Mestre do degradê. 10 anos de navalha e zero cortes tortos.'),
    ('Diego Martins', 'Barba é com ele: toalha quente, navalha e acabamento impecável.'),
    ('Lucas Almeida', 'Cortes clássicos e modernos, com aquela conversa boa de bônus.');

INSERT INTO offering (name, description, duration_minutes, price_cents) VALUES
    ('Corte clássico',   'Tesoura e máquina, lavagem e finalização.',           30, 4500),
    ('Degradê',          'Fade do zero ao topo, com acabamento na navalha.',    45, 5500),
    ('Barba completa',   'Toalha quente, navalha e hidratação.',                30, 3500),
    ('Corte + barba',    'O combo completo para sair renovado.',                60, 7500),
    ('Sobrancelha',      'Alinhamento rápido na navalha.',                      15, 1500);
