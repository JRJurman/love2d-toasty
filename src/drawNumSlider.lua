function drawNumSlider(x, y, width, displayValue, min, max)
	love.graphics.setColor(1, 1, 1)
	love.graphics.printf(displayValue, x, y - 25, width, 'right')
end
